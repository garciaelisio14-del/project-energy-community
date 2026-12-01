package ao.ucan.sdp2.central.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/** Contador do sequenceNumber de cada emissor. */
@Document("outbound_sequences")
public record SequenceDocument(@Id String id, long value) {
}