package ao.ucan.sdp2.contracts;

import ao.ucan.sdp2.contracts.payload.HeartbeatPayload;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EventEnvelopeTest {

    @Test
    void shouldGenerateUniqueEventIds() {
        var payload = new HeartbeatPayload("UP", 10);
        var a = EventEnvelope.of(EventType.NODE_HEARTBEAT, "node-a", 1, null, payload);
        var b = EventEnvelope.of(EventType.NODE_HEARTBEAT, "node-a", 2, null, payload);

        assertNotEquals(a.eventId(), b.eventId());
        assertEquals(EventEnvelope.CURRENT_SCHEMA_VERSION, a.schemaVersion());
    }

    @Test
    void shouldRejectNegativeSequenceNumber() {
        var payload = new HeartbeatPayload("UP", 10);
        assertThrows(IllegalArgumentException.class,
                () -> EventEnvelope.of(EventType.NODE_HEARTBEAT, "node-a", -1, null, payload));
    }

    @Test
    void eventTypeShouldMapToExactTopic() {
        assertEquals("energy.deficit.detected", EventType.ENERGY_DEFICIT_DETECTED.topic());
        assertEquals("energy.node.heartbeat", EventType.NODE_HEARTBEAT.topic());
    }
}