package ao.ucan.sdp2.consumernode.chaos;

public enum ChaosMode {
    NORMAL,      // funcionamento normal
    FAIL,        // nó "mudo": sem heartbeats, sem publicar, sem consumir
    LATENCY,     // atrasa cada publicação e cada processamento
    DUPLICATE    // envia cada evento duas vezes (mesmo eventId)
}