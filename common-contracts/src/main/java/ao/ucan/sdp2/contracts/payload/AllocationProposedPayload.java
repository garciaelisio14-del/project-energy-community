package ao.ucan.sdp2.contracts.payload;

import ao.ucan.sdp2.contracts.EventPayload;

public record AllocationProposedPayload(
        String allocationId,
        String requestId,
        String providerNodeId,
        String receiverNodeId,
        double allocatedKwh,
        double unmetKwh) implements EventPayload {
}