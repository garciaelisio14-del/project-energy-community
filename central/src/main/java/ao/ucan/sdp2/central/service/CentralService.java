package ao.ucan.sdp2.central.service;

import ao.ucan.sdp2.central.config.CentralConfig;
import ao.ucan.sdp2.central.config.CentralProperties;
import ao.ucan.sdp2.central.domain.EnergyState;
import ao.ucan.sdp2.central.kafka.EventPublisher;
import ao.ucan.sdp2.central.persistence.CentralStateDocument;
import ao.ucan.sdp2.central.persistence.CentralStateRepository;
import ao.ucan.sdp2.contracts.EventEnvelope;
import ao.ucan.sdp2.contracts.EventType;
import ao.ucan.sdp2.contracts.payload.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
public class CentralService {

    private static final Logger log = LoggerFactory.getLogger(CentralService.class);

    private final EnergyState state;
    private final EventPublisher publisher;
    private final CentralStateRepository stateRepository;
    private final CentralProperties props;
    private final Instant startedAt = Instant.now();

    public CentralService(EnergyState state, EventPublisher publisher,
                          CentralStateRepository stateRepository, CentralProperties props) {
        this.state = state;
        this.publisher = publisher;
        this.stateRepository = stateRepository;
        this.props = props;
    }

    /** Um nó (via Coordinator) pede energia à central. */
    public void handleRequest(EventEnvelope<EnergyRequestCreatedPayload> envelope) {
        EnergyRequestCreatedPayload request = envelope.payload();
        double granted = state.supply(request.requestedKwh());
        saveState();

        boolean accepted = granted > 0;
        String reason = granted >= request.requestedKwh() - 1e-9 ? "FULLY_SATISFIED"
                : accepted ? "PARTIALLY_SATISFIED" : "NO_ENERGY_AVAILABLE";

        String correlationId = request.requestId() != null ? request.requestId() : envelope.correlationId();

        publisher.publish(EventType.ENERGY_ALLOCATION_CONFIRMED, request.requesterNodeId(), correlationId,
                new AllocationConfirmedPayload(UUID.randomUUID().toString(), accepted, granted, reason));
        publishStorage();

        log.info("Pedido {} de {}: pedido={} kWh, concedido={} kWh ({})",
                request.requestId(), request.requesterNodeId(), request.requestedKwh(), granted, reason);
    }

    /** Fim de um intervalo simulado: atualiza o estado e publica produção, reserva e oferta. */
    public void tick() {
        EnergyState.Snapshot s = state.nextInterval();
        saveState();

        publisher.publish(EventType.ENERGY_PRODUCTION_UPDATED, props.nodeId(), null,
                new ProductionUpdatedPayload(s.productionKw(), s.producedKwh(), s.intervalMinutes()));
        publishStorage();
        publisher.publish(EventType.ENERGY_OFFER_CREATED, props.nodeId(), null,
                new EnergyOfferCreatedPayload(UUID.randomUUID().toString(), props.nodeId(),
                        s.availableKwh(), s.supplyLimitKw()));
    }

    public void heartbeat() {
        long uptime = Duration.between(startedAt, Instant.now()).toSeconds();
        publisher.publish(EventType.NODE_HEARTBEAT, props.nodeId(), null,
                new HeartbeatPayload("UP", uptime));
    }

    private void publishStorage() {
        EnergyState.Snapshot s = state.snapshot();
        publisher.publish(EventType.ENERGY_STORAGE_UPDATED, props.nodeId(), null,
                new StorageUpdatedPayload(s.storageCapacityKwh(), s.storedKwh(), s.minReserveKwh(),
                        s.chargeLimitKw(), s.supplyLimitKw()));
    }

    private void saveState() {
        stateRepository.save(new CentralStateDocument(CentralConfig.STATE_ID, state.storedKwh(), Instant.now()));
    }
}