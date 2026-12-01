package ao.ucan.sdp2.consumernode.service;

import ao.ucan.sdp2.consumernode.api.DeviceRequest;
import ao.ucan.sdp2.consumernode.domain.*;
import ao.ucan.sdp2.contracts.Priority;
import org.springframework.stereotype.Service;

import java.util.EnumSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class DeviceService {

    private final DeviceRepository repository;
    private final NodeService nodeService;

    public DeviceService(DeviceRepository repository, NodeService nodeService) {
        this.repository = repository;
        this.nodeService = nodeService;
    }

    public List<Device> list(DeviceType type) {
        return type == null ? repository.findAll() : repository.findByType(type);
    }

    public Device get(String id) {
        return repository.findById(id).orElseThrow(() -> new NoSuchElementException("Device not found: " + id));
    }

    public Device create(DeviceRequest r) {
        return nodeService.runAndRecalculate("DEVICE_ADDED", () -> {
            String id = (r.id() != null && !r.id().isBlank()) ? r.id() : UUID.randomUUID().toString();
            if (repository.existsById(id)) {
                throw new IllegalArgumentException("Device already exists: " + id);
            }
            Device device = normalize(new Device(id, r.name(), r.type(), r.state(), r.powerKw(), r.priority(),
                    r.profile(), r.currentProductionKw(), r.capacityKwh(), r.storedKwh(), r.minReserveKwh(),
                    r.chargeLimitKw(), r.dischargeLimitKw()));
            return repository.save(device);
        });
    }

    /** Atualização parcial: só os campos enviados mudam. */
    public Device update(String id, DeviceRequest r) {
        return nodeService.runAndRecalculate("DEVICE_UPDATED", () -> {
            Device old = get(id);
            if (r.type() != null && r.type() != old.type()) {
                throw new IllegalArgumentException("Device type cannot be changed");
            }
            Device merged = new Device(old.id(), pick(r.name(), old.name()), old.type(),
                    pick(r.state(), old.state()), pick(r.powerKw(), old.powerKw()),
                    pick(r.priority(), old.priority()), pick(r.profile(), old.profile()),
                    pick(r.currentProductionKw(), old.currentProductionKw()),
                    pick(r.capacityKwh(), old.capacityKwh()), pick(r.storedKwh(), old.storedKwh()),
                    pick(r.minReserveKwh(), old.minReserveKwh()),
                    pick(r.chargeLimitKw(), old.chargeLimitKw()),
                    pick(r.dischargeLimitKw(), old.dischargeLimitKw()));
            return repository.save(normalize(merged));
        });
    }

    public Device setActive(String id, boolean active) {
        return nodeService.runAndRecalculate(active ? "DEVICE_ACTIVATED" : "DEVICE_DEACTIVATED", () -> {
            Device d = get(id);
            DeviceState state = switch (d.type()) {
                case CONSUMPTION -> active ? DeviceState.ON : DeviceState.OFF;
                case PRODUCTION, STORAGE -> active ? DeviceState.ACTIVE : DeviceState.INACTIVE;
            };
            return repository.save(d.withState(state));
        });
    }

    public void delete(String id) {
        nodeService.runAndRecalculate("DEVICE_REMOVED", () -> {
            get(id);   // 404 se não existir
            repository.deleteById(id);
            return null;
        });
    }

    // ---------- validação e valores por defeito ----------

    private Device normalize(Device d) {
        require(d.name() != null && !d.name().isBlank(), "name is required");
        require(d.type() != null, "type is required");
        return switch (d.type()) {
            case CONSUMPTION -> normalizeConsumption(d);
            case PRODUCTION -> normalizeProduction(d);
            case STORAGE -> normalizeStorage(d);
        };
    }

    private Device normalizeConsumption(Device d) {
        require(d.powerKw() != null && d.powerKw() > 0, "powerKw must be > 0");
        DeviceState state = d.state() != null ? d.state() : DeviceState.ON;
        requireState(state, EnumSet.of(DeviceState.ON, DeviceState.OFF, DeviceState.ACTIVE, DeviceState.UNAVAILABLE), d.type());
        UsageProfile p = d.profile() != null ? d.profile() : UsageProfile.always();
        require(p.startHour() >= 0 && p.startHour() <= 23 && p.endHour() >= 1 && p.endHour() <= 24
                && p.startHour() != p.endHour(), "profile hours invalid (start 0-23, end 1-24, start != end)");
        require(p.dutyCycle() > 0 && p.dutyCycle() <= 1, "profile.dutyCycle must be in (0, 1]");
        Priority priority = d.priority() != null ? d.priority() : Priority.MEDIUM;
        return new Device(d.id(), d.name(), d.type(), state, d.powerKw(), priority, p,
                null, null, null, null, null, null);
    }

    private Device normalizeProduction(Device d) {
        require(d.powerKw() != null && d.powerKw() > 0, "powerKw (capacity) must be > 0");
        DeviceState state = d.state() != null ? d.state() : DeviceState.ACTIVE;
        requireState(state, EnumSet.of(DeviceState.ACTIVE, DeviceState.AVAILABLE, DeviceState.INACTIVE, DeviceState.UNAVAILABLE), d.type());
        double current = d.currentProductionKw() != null ? d.currentProductionKw() : d.powerKw();
        require(current >= 0 && current <= d.powerKw(), "currentProductionKw must be between 0 and powerKw");
        return new Device(d.id(), d.name(), d.type(), state, d.powerKw(), null, null,
                current, null, null, null, null, null);
    }

    private Device normalizeStorage(Device d) {
        require(d.capacityKwh() != null && d.capacityKwh() > 0, "capacityKwh must be > 0");
        double stored = d.storedKwh() != null ? d.storedKwh() : 0;
        double min = d.minReserveKwh() != null ? d.minReserveKwh() : 0;
        require(stored >= 0 && stored <= d.capacityKwh(), "storedKwh must be between 0 and capacityKwh");
        require(min >= 0 && min <= d.capacityKwh(), "minReserveKwh must be between 0 and capacityKwh");
        require(d.chargeLimitKw() != null && d.chargeLimitKw() > 0, "chargeLimitKw must be > 0");
        require(d.dischargeLimitKw() != null && d.dischargeLimitKw() > 0, "dischargeLimitKw must be > 0");
        DeviceState state = d.state() != null ? d.state() : DeviceState.ACTIVE;
        requireState(state, EnumSet.of(DeviceState.ACTIVE, DeviceState.INACTIVE, DeviceState.UNAVAILABLE), d.type());
        return new Device(d.id(), d.name(), d.type(), state, null, null, null,
                null, d.capacityKwh(), stored, min, d.chargeLimitKw(), d.dischargeLimitKw());
    }

    private static void requireState(DeviceState state, EnumSet<DeviceState> allowed, DeviceType type) {
        require(allowed.contains(state), "state " + state + " is not valid for " + type + ". Allowed: " + allowed);
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }

    private static <T> T pick(T newValue, T oldValue) {
        return newValue != null ? newValue : oldValue;
    }
}