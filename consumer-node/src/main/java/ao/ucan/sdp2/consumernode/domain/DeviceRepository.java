package ao.ucan.sdp2.consumernode.domain;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface DeviceRepository extends MongoRepository<Device, String> {

    List<Device> findByType(DeviceType type);
}