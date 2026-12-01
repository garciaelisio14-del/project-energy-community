package ao.ucan.sdp2.consumernode.service;

import ao.ucan.sdp2.consumernode.config.NodeProperties;
import ao.ucan.sdp2.consumernode.domain.*;
import ao.ucan.sdp2.consumernode.kafka.EventPublisher;
import ao.ucan.sdp2.contracts.EventEnvelope;
import ao.ucan.sdp2.contracts.EventType;
import ao.ucan.sdp2.contracts.payload.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.function.Supplier;

import static ao.ucan.sdp2.consumernode.domain.Energy.round;

@Service
public class NodeService {

    private static final Logger log = LoggerFactory.getLogger(NodeService.class);
    private static final double EPS = 1e-9;

    private final DeviceRepository devices;
    private final EventPublisher publisher;
    private final SimulationClock clock;
    private final NodeProperties props;

    /** Movimentos de energia do intervalo atual (em memória; zera no fim de cada intervalo). */
    private Ledger ledger = Ledger.EMPTY;

    public NodeService(DeviceRepository devices, EventPublisher publisher,
                       SimulationClock clock, NodeProperties props) {
        this.devices = devices;
        this.publisher = publisher;
        this.clock = clock;
        this.props = props;
    }

    /** Ao arrancar (ou reiniciar), o nó anuncia o seu estado à rede: é a recuperação após falha. */
    @EventListener(ApplicationReadyEvent.class)
    public void onReady() {
        recalculateAndPublish("STARTUP");
    }

    public synchronized Balance currentBalance() {
        return BalanceCalculator.compute(devices.findAll(), clock.currentHour(), props.intervalMinutes(), ledger);
    }

    /** Executa uma alteração de dispositivos e, se correr bem, recalcula e publica. Tudo sob o mesmo lock. */
    public synchronized <T> T runAndRecalculate(String reason, Supplier<T> action) {
        T result = action.get();
        recalculateAndPublish(reason);
        return result;
    }

    public synchronized void recalculateAndPublish(String reason) {
        Balance b = currentBalance();
        publishBalance(b);
        log.info("[{}] produção={} kWh, consumo={} kWh, excedente={} kWh, défice={} kWh",
                reason, b.producedKwh(), b.consumedKwh(), b.surplusKwh(), b.deficitKwh());
    }

    /** Fim do intervalo: cobre o défice com a bateria local e começa um novo intervalo. */
    public synchronized void closeInterval() {
        Balance b = currentBalance();
        if (b.netKwh() < 0) {
            double used = dischargeBatteries(Math.min(-b.netKwh(), b.dischargeableKwh()));
            log.info("Intervalo fechado: bateria descarregou {} kWh", used);
        }
        ledger = Ledger.EMPTY;
        recalculateAndPublish("INTERVAL_CLOSED");
    }

    /** O Coordinator propõe uma alocação. Só o fornecedor responde. */
    public synchronized void handleProposed(EventEnvelope<AllocationProposedPayload> envelope) {
        AllocationProposedPayload p = envelope.payload();
        String me = props.id();
        if (!me.equals(p.providerNodeId())) {
            return;
        }

        Balance b = currentBalance();
        boolean selfCharge = me.equals(p.receiverNodeId());   // fornecedor == recetor: carregar bateria
        double confirmed;
        String reason;

        if (selfCharge) {
            double chargeableLeft = Math.max(0, b.chargeableKwh() - ledger.chargedKwh());
            double target = Math.min(p.allocatedKwh(), Math.min(b.surplusKwh(), chargeableLeft));
            confirmed = chargeBatteries(target);
            ledger = ledger.addCharged(confirmed);
            reason = reasonFor(confirmed, p.allocatedKwh(), "CHARGED", "PARTIALLY_CHARGED", "CANNOT_CHARGE");
        } else {
            confirmed = round(Math.min(p.allocatedKwh(), b.surplusKwh()));
            ledger = ledger.addExported(confirmed);
            reason = reasonFor(confirmed, p.allocatedKwh(), "SUPPLIED", "PARTIALLY_SUPPLIED", "NO_SURPLUS");
        }

        // chave = beneficiário; correlationId = requestId
        publisher.publish(EventType.ENERGY_ALLOCATION_CONFIRMED, p.receiverNodeId(), p.requestId(),
                new AllocationConfirmedPayload(p.allocationId(), confirmed > 0, confirmed, reason));
        recalculateAndPublish("ALLOCATION_PROPOSED");
    }

    /** Confirmação de energia destinada a este nó (vinda da central ou de outro nó). */
    public synchronized void handleConfirmed(String key, EventEnvelope<AllocationConfirmedPayload> envelope) {
        AllocationConfirmedPayload p = envelope.payload();
        if (!props.id().equals(key)) {
            return;   // não é para mim
        }
        if (props.id().equals(envelope.nodeId())) {
            return;   // fui eu que confirmei (já apliquei localmente)
        }
        if (!p.accepted() || p.confirmedKwh() <= 0) {
            return;
        }
        ledger = ledger.addImported(p.confirmedKwh());
        recalculateAndPublish("ENERGY_RECEIVED");
    }

    // ---------- auxiliares ----------

    private void publishBalance(Balance b) {
        String node = props.id();
        double h = props.intervalMinutes() / 60.0;

        publisher.publish(EventType.ENERGY_PRODUCTION_UPDATED, node, null,
                new ProductionUpdatedPayload(b.productionKw(), b.producedKwh(), b.intervalMinutes()));
        publisher.publish(EventType.ENERGY_CONSUMPTION_UPDATED, node, null,
                new ConsumptionUpdatedPayload(b.consumptionKw(), b.consumedKwh(), b.intervalMinutes()));
        publisher.publish(EventType.ENERGY_STORAGE_UPDATED, node, null,
                new StorageUpdatedPayload(b.storageCapacityKwh(), b.storedKwh(), b.minReserveKwh(),
                        b.chargeLimitKw(), b.dischargeLimitKw()));

        if (b.surplusKwh() > 0) {
            publisher.publish(EventType.ENERGY_SURPLUS_DETECTED, node, null,
                    new SurplusDetectedPayload(b.surplusKwh(), round(b.surplusKwh() / h)));
            publisher.publish(EventType.ENERGY_OFFER_CREATED, node, null,
                    new EnergyOfferCreatedPayload(UUID.randomUUID().toString(), node,
                            b.surplusKwh(), round(b.surplusKwh() / h)));
        } else if (b.deficitKwh() > 0) {
            publisher.publish(EventType.ENERGY_DEFICIT_DETECTED, node, null,
                    new DeficitDetectedPayload(b.deficitKwh(), round(b.deficitKwh() / h), b.deficitPriority()));
        }
    }

    private double chargeBatteries(double kwh) {
        double h = props.intervalMinutes() / 60.0;
        double remaining = kwh;
        for (Device d : devices.findByType(DeviceType.STORAGE)) {
            if (d.state() != DeviceState.ACTIVE || remaining <= EPS) {
                continue;
            }
            double room = Math.min(d.capacityKwh() - d.storedKwh(), d.chargeLimitKw() * h);
            double add = Math.min(remaining, Math.max(0, room));
            if (add > 0) {
                devices.save(d.withStoredKwh(round(d.storedKwh() + add)));
                remaining -= add;
            }
        }
        return round(kwh - remaining);
    }

    private double dischargeBatteries(double kwh) {
        double h = props.intervalMinutes() / 60.0;
        double remaining = kwh;
        for (Device d : devices.findByType(DeviceType.STORAGE)) {
            if (d.state() != DeviceState.ACTIVE || remaining <= EPS) {
                continue;
            }
            double available = Math.min(Math.max(0, d.storedKwh() - d.minReserveKwh()), d.dischargeLimitKw() * h);
            double take = Math.min(remaining, available);
            if (take > 0) {
                devices.save(d.withStoredKwh(round(d.storedKwh() - take)));
                remaining -= take;
            }
        }
        return round(kwh - remaining);
    }

    private static String reasonFor(double confirmed, double requested, String full, String partial, String none) {
        if (confirmed <= EPS) {
            return none;
        }
        return confirmed >= requested - EPS ? full : partial;
    }
}