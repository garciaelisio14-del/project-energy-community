package ao.ucan.sdp2.central.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/** Guarda a energia da reserva para sobreviver a reinícios. */
@Document("central_state")
public record CentralStateDocument(@Id String id, double storedKwh, Instant updatedAt) {
}