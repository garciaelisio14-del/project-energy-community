package ao.ucan.sdp2.consumernode.persistence;

import ao.ucan.sdp2.contracts.EventEnvelope;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class IdempotencyService {

    private final ProcessedEventRepository repository;

    public IdempotencyService(ProcessedEventRepository repository) {
        this.repository = repository;
    }

    /**
     * Regista o evento como processado.
     * Devolve false se o eventId já existia (duplicado), graças ao índice único.
     */
    public boolean markAsProcessed(EventEnvelope<?> envelope) {
        try {
            repository.insert(new ProcessedEvent(
                    UUID.randomUUID().toString(),
                    envelope.eventId(),
                    Instant.now(),
                    envelope.eventType().name(),
                    envelope.nodeId()));
            return true;
        } catch (DuplicateKeyException e) {
            return false;
        }
    }

    /** Remove o registo quando o processamento falha, para a nova tentativa não ser tratada como duplicado. */
    public void unmark(String eventId) {
        repository.deleteByEventId(eventId);
    }
}