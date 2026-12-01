package ao.ucan.sdp2.consumernode.domain;

import ao.ucan.sdp2.contracts.Priority;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Dispositivo de um nó. Os campos usados dependem do tipo:
 * CONSUMPTION: powerKw, priority, profile
 * PRODUCTION:  powerKw (capacidade), currentProductionKw
 * STORAGE:     capacityKwh, storedKwh, minReserveKwh, chargeLimitKw, dischargeLimitKw
 */
@Document("devices")
public record Device(
        @Id String id,
        String name,
        DeviceType type,
        DeviceState state,
        Double powerKw,
        Priority priority,
        UsageProfile profile,
        Double currentProductionKw,
        Double capacityKwh,
        Double storedKwh,
        Double minReserveKwh,
        Double chargeLimitKw,
        Double dischargeLimitKw) {

    public Device withState(DeviceState newState) {
        return new Device(id, name, type, newState, powerKw, priority, profile,
                currentProductionKw, capacityKwh, storedKwh, minReserveKwh, chargeLimitKw, dischargeLimitKw);
    }

    public Device withStoredKwh(double newStoredKwh) {
        return new Device(id, name, type, state, powerKw, priority, profile,
                currentProductionKw, capacityKwh, newStoredKwh, minReserveKwh, chargeLimitKw, dischargeLimitKw);
    }
}