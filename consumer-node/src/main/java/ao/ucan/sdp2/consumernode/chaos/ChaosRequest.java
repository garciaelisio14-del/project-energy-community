package ao.ucan.sdp2.consumernode.chaos;

public record ChaosRequest(ChaosMode mode, Long latencyMs) {
}