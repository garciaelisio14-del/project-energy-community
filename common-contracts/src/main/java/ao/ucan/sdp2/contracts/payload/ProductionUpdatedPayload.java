package ao.ucan.sdp2.contracts.payload;

import ao.ucan.sdp2.contracts.EventPayload;

/** Produção atual de um nó no intervalo de simulação. */
public record ProductionUpdatedPayload(
        double productionKw,
        double producedKwh,
        int intervalMinutes) implements EventPayload {
}