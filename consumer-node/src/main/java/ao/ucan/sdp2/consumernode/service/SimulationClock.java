package ao.ucan.sdp2.consumernode.service;

import ao.ucan.sdp2.consumernode.config.NodeProperties;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.time.ZoneId;

/** Relógio da simulação: hora real, ou uma hora forçada para as demonstrações. */
@Component
public class SimulationClock {

    private final ZoneId zone;
    private volatile int overrideHour = -1;

    public SimulationClock(NodeProperties props) {
        this.zone = ZoneId.of(props.zone());
    }

    public int currentHour() {
        return overrideHour >= 0 ? overrideHour : LocalTime.now(zone).getHour();
    }

    /** 0..23 força a hora; -1 volta à hora real. */
    public void setOverride(int hour) {
        if (hour < -1 || hour > 23) {
            throw new IllegalArgumentException("hour must be -1 (real time) or between 0 and 23");
        }
        this.overrideHour = hour;
    }
}