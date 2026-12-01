package ao.ucan.sdp2.consumernode.chaos;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;
import org.springframework.kafka.listener.MessageListenerContainer;
import org.springframework.stereotype.Service;

@Service
public class ChaosService {

    private static final Logger log = LoggerFactory.getLogger(ChaosService.class);

    private final KafkaListenerEndpointRegistry registry;
    private volatile ChaosMode mode = ChaosMode.NORMAL;
    private volatile long latencyMs = 0;

    public ChaosService(KafkaListenerEndpointRegistry registry) {
        this.registry = registry;
    }

    public synchronized ChaosStatus apply(ChaosRequest request) {
        ChaosMode requested = request.mode();
        if (requested == null) {
            throw new IllegalArgumentException("mode is required");
        }
        long latency = 0;
        if (requested == ChaosMode.LATENCY) {
            latency = request.latencyMs() != null ? request.latencyMs() : 0;
            if (latency < 1 || latency > 60000) {
                throw new IllegalArgumentException("latencyMs must be between 1 and 60000 in LATENCY mode");
            }
        }

        ChaosMode previous = this.mode;
        this.mode = requested;
        this.latencyMs = latency;

        // FAIL: pausa os consumidores Kafka (as mensagens ficam à espera no Kafka)
        if (requested == ChaosMode.FAIL && previous != ChaosMode.FAIL) {
            registry.getListenerContainers().forEach(MessageListenerContainer::pause);
        }
        // Recuperação: retoma os consumidores e vai consumir o que ficou em atraso
        if (requested != ChaosMode.FAIL && previous == ChaosMode.FAIL) {
            registry.getListenerContainers().forEach(MessageListenerContainer::resume);
        }
        log.warn("CHAOS: modo {} -> {} (latência={} ms)", previous, requested, latency);
        return status();
    }

    public ChaosStatus status() {
        return new ChaosStatus(mode, latencyMs);
    }

    public ChaosMode mode() {
        return mode;
    }

    public boolean isFailed() {
        return mode == ChaosMode.FAIL;
    }

    public void applyLatency() {
        long ms = latencyMs;
        if (mode == ChaosMode.LATENCY && ms > 0) {
            try {
                Thread.sleep(ms);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}