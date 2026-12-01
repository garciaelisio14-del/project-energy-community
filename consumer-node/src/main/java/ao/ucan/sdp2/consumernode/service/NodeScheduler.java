package ao.ucan.sdp2.consumernode.service;

import ao.ucan.sdp2.consumernode.chaos.ChaosMode;
import ao.ucan.sdp2.consumernode.chaos.ChaosService;
import ao.ucan.sdp2.consumernode.config.NodeProperties;
import ao.ucan.sdp2.consumernode.kafka.EventPublisher;
import ao.ucan.sdp2.contracts.EventType;
import ao.ucan.sdp2.contracts.payload.HeartbeatPayload;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

@Component
public class NodeScheduler {

    private final NodeService nodeService;
    private final EventPublisher publisher;
    private final ChaosService chaos;
    private final NodeProperties props;
    private final Instant startedAt = Instant.now();

    public NodeScheduler(NodeService nodeService, EventPublisher publisher,
                         ChaosService chaos, NodeProperties props) {
        this.nodeService = nodeService;
        this.publisher = publisher;
        this.chaos = chaos;
        this.props = props;
    }

    @Scheduled(fixedRateString = "${node.tick-ms}")
    public void tick() {
        if (chaos.isFailed()) {
            return;   // nó "em falha" não processa intervalos
        }
        nodeService.closeInterval();
    }

    @Scheduled(fixedRateString = "${node.heartbeat-interval-ms}")
    public void heartbeat() {
        String status = chaos.mode() == ChaosMode.LATENCY ? "DEGRADED" : "UP";
        long uptime = Duration.between(startedAt, Instant.now()).toSeconds();
        publisher.publish(EventType.NODE_HEARTBEAT, props.id(), null, new HeartbeatPayload(status, uptime));
    }
}