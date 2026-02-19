package com.example.baggage;

import com.example.baggage.enumeration.EventType;
import com.example.baggage.model.Baggage;
import com.example.baggage.model.TrackingEvent;
import com.example.baggage.formatter.PlainTextFormatter;
import org.junit.Test;
import static org.junit.Assert.*;

public class CharacterizationTest {
    @Test
    public void testPlainTextOutput_unmodified() {
        Baggage b = new Baggage("BG12345","John Doe","AA100");
        b.addEvent(new TrackingEvent("2025-10-20T08:05", EventType.CHECKED_IN, "Terminal 1"));
        b.addEvent(new TrackingEvent("2025-10-20T09:30", EventType.LOADED, "Gate A12"));
        b.addEvent(new TrackingEvent("2025-10-20T13:45", EventType.OFFLOADED, "Destination"));

        PlainTextFormatter f = new PlainTextFormatter();
        String out = f.format(b);

        String expected = "Baggage ID: BG12345\n" +
                          "Passenger: John Doe\n" +
                          "Flight: AA100\n" +
                          "Status: OFFLOADED\n" +
                          "Events:\n" +
                          "  2025-10-20T08:05: CHECKED_IN at Terminal 1\n" +
                          "  2025-10-20T09:30: LOADED at Gate A12\n" +
                          "  2025-10-20T13:45: OFFLOADED at Destination\n\n";

        assertEquals(expected, out); // <--- DO NOT CHANGE THIS ASSERT
    }
}
