package com.example.baggage.formatter;

import com.example.baggage.model.Baggage;
import com.example.baggage.enumeration.EventType;
import com.example.baggage.model.TrackingEvent;

public class PlainTextFormatter implements ReportFormatter {
    @Override
    public String format(Baggage b) {
        StringBuilder sb = new StringBuilder();
        sb.append("Baggage ID: ").append(b.getId()).append("\n");
        sb.append("Passenger: ").append(b.getPassenger()).append("\n");
        sb.append("Flight: ").append(b.getFlight()).append("\n");
        EventType status = b.getLatestStatus();
        sb.append("Status: ").append(status == null ? "UNKNOWN" : status.name()).append("\n");
        sb.append("Events:\n");
        for (TrackingEvent e : b.getEvents()) {
            sb.append("  ").append(e.getTimestamp()).append(": ")
              .append(e.getType().name()).append(" at ").append(e.getLocation()).append("\n");
        }
        sb.append("\n");
        return sb.toString();
    }
}
