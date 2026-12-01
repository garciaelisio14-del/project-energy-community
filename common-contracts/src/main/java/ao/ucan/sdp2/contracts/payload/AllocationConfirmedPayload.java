package ao.ucan.sdp2.contracts.payload;

import ao.ucan.sdp2.contracts.EventPayload;

/** Confirmação (ou recusa) de uma alocação. */
public record AllocationConfirmedPayload(
        String allocationId,
        boolean accepted,
        double confirmedKwh,
        String reason) implements EventPayload {
}