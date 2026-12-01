package ao.ucan.sdp2.central.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Lê o bloco "central:" do application.yml. */
@ConfigurationProperties(prefix = "central")
public record CentralProperties(
        String nodeId,
        double productionCapacityKw,
        double storageCapacityKwh,
        double initialStoredKwh,
        double minReserveKwh,
        double supplyLimitKw,
        double chargeLimitKw,
        int intervalMinutes,
        long tickMs,
        long heartbeatIntervalMs) {
}