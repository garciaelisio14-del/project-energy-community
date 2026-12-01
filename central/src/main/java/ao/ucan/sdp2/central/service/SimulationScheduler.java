package ao.ucan.sdp2.central.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class SimulationScheduler {

    private final CentralService centralService;

    public SimulationScheduler(CentralService centralService) {
        this.centralService = centralService;
    }

    @Scheduled(fixedRateString = "${central.tick-ms}")
    public void tick() {
        centralService.tick();
    }

    @Scheduled(fixedRateString = "${central.heartbeat-interval-ms}")
    public void heartbeat() {
        centralService.heartbeat();
    }
}