package ao.ucan.sdp2.contracts.payload;

import ao.ucan.sdp2.contracts.EventPayload;

/** Publicado pelo Coordinator quando um nó deixa de enviar heartbeats. */
public record NodeUnavailablePayload(
        String unavailableNodeId,
        long lastHeartbeatEpochMs,
        String reason) implements EventPayload {
}