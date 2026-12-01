package ao.ucan.sdp2.contracts;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Envelope padrão de todos os eventos Kafka.
 *
 * @param eventId        UUID único; é a chave de idempotência (processed_events)
 * @param eventType      tipo do evento
 * @param schemaVersion  versão do contrato (começa em 1)
 * @param nodeId         emissor (node-a, node-b, coordinator, central)
 * @param sequenceNumber contador crescente por emissor; deteta atrasos e desordem
 * @param timestamp      momento de criação (UTC)
 * @param correlationId  liga pedido, proposta e confirmação (opcional)
 * @param payload        dados específicos do evento
 */
public record EventEnvelope<T extends EventPayload>(
        String eventId,
        EventType eventType,
        int schemaVersion,
        String nodeId,
        long sequenceNumber,
        Instant timestamp,
        String correlationId,
        T payload) {

    public static final int CURRENT_SCHEMA_VERSION = 1;

    public EventEnvelope {
        Objects.requireNonNull(eventId, "eventId is required");
        Objects.requireNonNull(eventType, "eventType is required");
        Objects.requireNonNull(nodeId, "nodeId is required");
        Objects.requireNonNull(timestamp, "timestamp is required");
        Objects.requireNonNull(payload, "payload is required");
        if (sequenceNumber < 0) {
            throw new IllegalArgumentException("sequenceNumber must be >= 0");
        }
    }

    /** Cria um envelope novo com eventId e timestamp gerados automaticamente. */
    public static <T extends EventPayload> EventEnvelope<T> of(
            EventType eventType, String nodeId, long sequenceNumber,
            String correlationId, T payload) {
        return new EventEnvelope<>(
                UUID.randomUUID().toString(),
                eventType,
                CURRENT_SCHEMA_VERSION,
                nodeId,
                sequenceNumber,
                Instant.now(),
                correlationId,
                payload);
    }
}