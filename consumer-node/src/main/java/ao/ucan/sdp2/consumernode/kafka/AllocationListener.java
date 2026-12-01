package ao.ucan.sdp2.consumernode.kafka;

import ao.ucan.sdp2.consumernode.chaos.ChaosService;
import ao.ucan.sdp2.consumernode.persistence.IdempotencyService;
import ao.ucan.sdp2.consumernode.service.NodeService;
import ao.ucan.sdp2.contracts.EventEnvelope;
import ao.ucan.sdp2.contracts.Topics;
import ao.ucan.sdp2.contracts.payload.AllocationConfirmedPayload;
import ao.ucan.sdp2.contracts.payload.AllocationProposedPayload;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@Component
public class AllocationListener {

    private static final Logger log = LoggerFactory.getLogger(AllocationListener.class);
    private static final TypeReference<EventEnvelope<AllocationProposedPayload>> PROPOSED =
            new TypeReference<>() { };
    private static final TypeReference<EventEnvelope<AllocationConfirmedPayload>> CONFIRMED =
            new TypeReference<>() { };

    private final JsonMapper jsonMapper;
    private final IdempotencyService idempotency;
    private final NodeService nodeService;
    private final ChaosService chaos;

    public AllocationListener(JsonMapper jsonMapper, IdempotencyService idempotency,
                              NodeService nodeService, ChaosService chaos) {
        this.jsonMapper = jsonMapper;
        this.idempotency = idempotency;
        this.nodeService = nodeService;
        this.chaos = chaos;
    }

    @KafkaListener(topics = Topics.ALLOCATION_PROPOSED, groupId = "${node.id}-proposed", concurrency = "3")
    public void onProposed(String message) {
        chaos.applyLatency();
        EventEnvelope<AllocationProposedPayload> envelope = jsonMapper.readValue(message, PROPOSED);
        process(envelope, () -> nodeService.handleProposed(envelope));
    }

    @KafkaListener(topics = Topics.ALLOCATION_CONFIRMED, groupId = "${node.id}-confirmed", concurrency = "3")
    public void onConfirmed(ConsumerRecord<String, String> record) {
        chaos.applyLatency();
        EventEnvelope<AllocationConfirmedPayload> envelope = jsonMapper.readValue(record.value(), CONFIRMED);
        process(envelope, () -> nodeService.handleConfirmed(record.key(), envelope));
    }

    private void process(EventEnvelope<?> envelope, Runnable action) {
        if (!idempotency.markAsProcessed(envelope)) {
            log.warn("Evento duplicado ignorado: eventId={}", envelope.eventId());
            return;
        }
        try {
            action.run();
        } catch (RuntimeException e) {
            idempotency.unmark(envelope.eventId());
            throw e;
        }
    }
}