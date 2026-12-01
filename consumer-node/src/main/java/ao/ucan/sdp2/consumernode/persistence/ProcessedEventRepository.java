package ao.ucan.sdp2.consumernode.persistence;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface ProcessedEventRepository extends MongoRepository<ProcessedEvent, String> {

    void deleteByEventId(String eventId);
}