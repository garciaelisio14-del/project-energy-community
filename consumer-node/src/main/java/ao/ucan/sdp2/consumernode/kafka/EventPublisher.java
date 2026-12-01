package ao.ucan.sdp2.consumernode.kafka;

import ao.ucan.sdp2.consumernode.chaos.ChaosMode;
import ao.ucan.sdp2.consumernode.chaos.ChaosService;
import ao.ucan.sdp2.consumernode.config.NodeProperties;
import ao.ucan.sdp2.consumernode.persistence.SequenceService;
import ao.ucan.sdp2.contracts.EventEnvelope;
import ao.ucan.sdp2.contracts.EventPayload;
import ao.ucan.sdp2.contracts.EventType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class EventPublisher {

    private static final Logger log = LoggerFactory.getLogger(EventPublisher.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper;
    private final SequenceService sequences;
    private final NodeProperties props;
    private final ChaosService chaos;

    public EventPublisher(KafkaTemplate<String, String> kafkaTemplate, JsonMapper jsonMapper,
                          SequenceService sequences, NodeProperties props, ChaosService chaos) {
        this.kafkaTemplate = kafkaTemplate;
        this.jsonMapper = jsonMapper;
        this.sequences = sequences;
        this.props = props;
        this.chaos = chaos;
    }

    /** synchronized: o sequenceNumber e o envio acontecem pela mesma ordem. */
    public synchronized <T extends EventPayload> void publish(
            EventType type, String key, String correlationId, T payload) {

        if (chaos.isFailed()) {
            log.warn("CHAOS FAIL: evento {} descartado (nó indisponível)", type);
            return;   // não consome número de sequência
        }
        chaos.applyLatency();

        long sequence = sequences.next(props.id());
        EventEnvelope<T> envelope = EventEnvelope.of(type, props.id(), sequence, correlationId, payload);
        String json = jsonMapper.writeValueAsString(envelope);

        kafkaTemplate.send(type.topic(), key, json);
        if (chaos.mode() == ChaosMode.DUPLICATE) {
            kafkaTemplate.send(type.topic(), key, json);   // mesmo eventId, enviado duas vezes
            log.warn("CHAOS DUPLICATE: {} seq={} enviado duas vezes", type, sequence);
        }
    }
}