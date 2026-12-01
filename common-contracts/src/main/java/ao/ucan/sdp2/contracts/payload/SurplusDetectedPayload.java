package ao.ucan.sdp2.contracts.payload;

import ao.ucan.sdp2.contracts.EventPayload;

/** Excedente disponibilizável (já descontadas as reservas locais). */
public record SurplusDetectedPayload(
        double surplusKwh,
        double availablePowerKw) implements EventPayload {
}