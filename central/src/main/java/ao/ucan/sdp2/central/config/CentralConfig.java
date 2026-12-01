package ao.ucan.sdp2.central.config;

import ao.ucan.sdp2.central.domain.EnergyState;
import ao.ucan.sdp2.central.persistence.CentralStateRepository;
import ao.ucan.sdp2.contracts.Topics;
import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;
import tools.jackson.core.JacksonException;

@Configuration
public class CentralConfig {

    public static final String STATE_ID = "central";

    /** Estado energético: recupera a energia guardada do Mongo (se existir) ao arrancar. */
    @Bean
    public EnergyState energyState(CentralProperties props, CentralStateRepository repository) {
        double stored = repository.findById(STATE_ID)
                .map(doc -> doc.storedKwh())
                .orElse(props.initialStoredKwh());
        return new EnergyState(props, stored);
    }

    /**
     * Tratamento de erros do consumidor: 2 novas tentativas (1 s entre elas);
     * se continuar a falhar, a mensagem vai para o tópico energy.dlq.
     * JSON inválido não faz sentido repetir, vai logo para a DLQ.
     */
    @Bean
    public DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<String, String> template) {
        var recoverer = new DeadLetterPublishingRecoverer(template,
                (record, ex) -> new TopicPartition(Topics.DLQ, -1));
        var handler = new DefaultErrorHandler(recoverer, new FixedBackOff(1000L, 2L));
        handler.addNotRetryableExceptions(JacksonException.class);
        return handler;
    }
}