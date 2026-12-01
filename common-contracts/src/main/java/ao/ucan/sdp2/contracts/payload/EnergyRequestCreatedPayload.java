package ao.ucan.sdp2.contracts.payload;

import ao.ucan.sdp2.contracts.EventPayload;
import ao.ucan.sdp2.contracts.Priority;

/** Pedido de energia (por exemplo, do Coordinator à Central). */
public record EnergyRequestCreatedPayload(
        String requestId,
        String requesterNodeId,
        double requestedKwh,
        Priority priority) implements EventPayload {
}