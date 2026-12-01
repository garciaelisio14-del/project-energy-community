package ao.ucan.sdp2.consumernode.persistence;

import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

@Service
public class SequenceService {

    private final MongoTemplate mongoTemplate;

    public SequenceService(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    /** Devolve o próximo número (1, 2, 3...). O $inc é atómico no Mongo. */
    public long next(String nodeId) {
        SequenceDocument doc = mongoTemplate.findAndModify(
                Query.query(Criteria.where("_id").is(nodeId)),
                new Update().inc("value", 1),
                FindAndModifyOptions.options().returnNew(true).upsert(true),
                SequenceDocument.class);
        return doc.value();
    }
}