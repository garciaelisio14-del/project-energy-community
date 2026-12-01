package ao.ucan.sdp2.contracts.payload;

import ao.ucan.sdp2.contracts.EventPayload;
import ao.ucan.sdp2.contracts.Priority;

/** Défice: energia que o nó não consegue cobrir sozinho. */
public record DeficitDetectedPayload(
        double deficitKwh,
        double deficitPowerKw,
        Priority priority) implements EventPayload {
}