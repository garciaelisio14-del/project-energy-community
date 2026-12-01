package ao.ucan.sdp2.central.kafka;

import ao.ucan.sdp2.central.config.CentralProperties;
import ao.ucan.sdp2.central.persistence.SequenceService;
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
    private final CentralProperties props;

    public EventPublisher(KafkaTemplate<String, String> kafkaTemplate, JsonMapper jsonMapper,
                          SequenceService sequences, CentralProperties props) {
        this.kafkaTemplate = kafkaTemplate;
        this.jsonMapper = jsonMapper;
        this.sequences = sequences;
        this.props = props;
    }

    /**
     * synchronized: garante que o número de sequência e o envio acontecem pela mesma
     * ordem, mesmo com várias threads a publicar. Sem isto, o 6 poderia sair antes do 5.
     */
    public synchronized <T extends EventPayload> void publish(
            EventType type, String key, String correlationId, T payload) {
        long sequence = sequences.next(props.nodeId());
        EventEnvelope<T> envelope = EventEnvelope.of(type, props.nodeId(), sequence, correlationId, payload);
        String json = jsonMapper.writeValueAsString(envelope);
        kafkaTemplate.send(type.topic(), key, json);
        log.debug("Evento enviado: {} seq={} chave={}", type, sequence, key);
    }
}