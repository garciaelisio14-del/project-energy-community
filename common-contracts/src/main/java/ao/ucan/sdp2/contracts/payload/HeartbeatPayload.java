package ao.ucan.sdp2.contracts.payload;

import ao.ucan.sdp2.contracts.EventPayload;

public record HeartbeatPayload(
        String status,
        long uptimeSeconds) implements EventPayload {
}