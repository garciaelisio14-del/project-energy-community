package ao.ucan.sdp2.contracts.payload;

import ao.ucan.sdp2.contracts.EventPayload;

/** Oferta de excedente por um nó ou pela Central. */
public record EnergyOfferCreatedPayload(
        String offerId,
        String providerNodeId,
        double offeredKwh,
        double maxPowerKw) implements EventPayload {
}