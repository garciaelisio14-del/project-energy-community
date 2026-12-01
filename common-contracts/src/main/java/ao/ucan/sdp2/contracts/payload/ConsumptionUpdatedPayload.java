package ao.ucan.sdp2.contracts.payload;

import ao.ucan.sdp2.contracts.EventPayload;

/** Consumo atual de um nó no intervalo de simulação. */
public record ConsumptionUpdatedPayload(
        double consumptionKw,
        double consumedKwh,
        int intervalMinutes) implements EventPayload {
}