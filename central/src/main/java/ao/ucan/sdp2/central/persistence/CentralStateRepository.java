package ao.ucan.sdp2.central.persistence;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface CentralStateRepository extends MongoRepository<CentralStateDocument, String> {
}