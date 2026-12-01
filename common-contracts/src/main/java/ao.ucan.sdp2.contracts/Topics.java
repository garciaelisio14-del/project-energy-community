package ao.ucan.sdp2.contracts;

public final class Topics {
    private Topics() {
    }

    public static final String PRODUCTION_UPDATED = "energy.production.updated";
    public static final String CONSUMPTION_UPDATED = "energy.consumption.updated";
    public static final String SURPLUS_DETECTED = "energy.surplus.detected";
    public static final String DEFICIT_DETECTED = "energy.deficit.detected";
    public static final String REQUEST_CREATED = "energy.request.created";
    public static final String OFFER_CREATED = "energy.offer.created";
    public static final String ALLOCATION_PROPOSED = "energy.allocation.proposed";
    public static final String ALLOCATION_CONFIRMED = "energy.allocation.confirmed";
    public static final String STORAGE_UPDATED = "energy.storage.updated";
    public static final String NODE_UNAVAILABLE = "energy.node.unavailable";
    public static final String NODE_HEARTBEAT = "energy.node.heartbeat";
    public static final String DLQ = "energy.dlq";
}
