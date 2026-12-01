package ao.ucan.sdp2.consumernode.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "node")
public record NodeProperties(
        String id,
        int intervalMinutes,
        long tickMs,
        long heartbeatIntervalMs,
        String zone) {
}