package com.example.baggage.model;

import com.example.baggage.enumeration.EventType;

public class TrackingEvent {
    private final String timestamp; // ISO-8601 short form for simplicity
    private final EventType type;
    private final String location;

    public TrackingEvent(String timestamp, EventType type, String location) {
        this.timestamp = timestamp;
        this.type = type;
        this.location = location;
    }

    public String getTimestamp() { return timestamp; }
    public EventType getType() { return type; }
    public String getLocation() { return location; }
}
