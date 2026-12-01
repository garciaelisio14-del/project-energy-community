package ao.ucan.sdp2.consumernode.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/** Eventos já processados (idempotência). eventId é único; processedAt expira em 24 h (TTL). */
@Document("processed_events")
public record ProcessedEvent(
        @Id String id,
        @Indexed(unique = true) String eventId,
        @Indexed(expireAfter = "24h") Instant processedAt,
        String eventType,
        String nodeId) {
}