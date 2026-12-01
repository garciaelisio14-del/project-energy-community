package ao.ucan.sdp2.central.kafka;

import ao.ucan.sdp2.central.persistence.IdempotencyService;
import ao.ucan.sdp2.central.service.CentralService;
import ao.ucan.sdp2.contracts.EventEnvelope;
import ao.ucan.sdp2.contracts.Topics;
import ao.ucan.sdp2.contracts.payload.EnergyRequestCreatedPayload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@Component
public class EnergyRequestListener {

    private static final Logger log = LoggerFactory.getLogger(EnergyRequestListener.class);
    private static final TypeReference<EventEnvelope<EnergyRequestCreatedPayload>> TYPE =
            new TypeReference<>() { };

    private final JsonMapper jsonMapper;
    private final IdempotencyService idempotency;
    private final CentralService centralService;

    public EnergyRequestListener(JsonMapper jsonMapper, IdempotencyService idempotency,
                                 CentralService centralService) {
        this.jsonMapper = jsonMapper;
        this.idempotency = idempotency;
        this.centralService = centralService;
    }

    /** concurrency = 3: uma thread por partição, por isso os pedidos são processados em paralelo. */
    @KafkaListener(topics = Topics.REQUEST_CREATED, concurrency = "3")
    public void onRequest(String message) {
        EventEnvelope<EnergyRequestCreatedPayload> envelope = jsonMapper.readValue(message, TYPE);

        if (!idempotency.markAsProcessed(envelope)) {
            log.warn("Evento duplicado ignorado: eventId={}", envelope.eventId());
            return;
        }
        try {
            centralService.handleRequest(envelope);
        } catch (RuntimeException e) {
            idempotency.unmark(envelope.eventId());   // permite nova tentativa
            throw e;
        }
    }
}