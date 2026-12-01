package ao.ucan.sdp2.central.persistence;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface ProcessedEventRepository extends MongoRepository<ProcessedEvent, String> {

    void deleteByEventId(String eventId);
}