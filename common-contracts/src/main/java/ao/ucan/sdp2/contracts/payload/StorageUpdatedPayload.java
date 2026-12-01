package ao.ucan.sdp2.contracts.payload;

import ao.ucan.sdp2.contracts.EventPayload;

/** Estado do armazenamento (baterias) de um nó ou da Central. */
public record StorageUpdatedPayload(
        double capacityKwh,
        double storedKwh,
        double minReserveKwh,
        double chargeLimitKw,
        double dischargeLimitKw) implements EventPayload {
}