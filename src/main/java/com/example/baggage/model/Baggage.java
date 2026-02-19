package com.example.baggage.model;

import com.example.baggage.enumeration.EventType;

import java.util.ArrayList;
import java.util.List;

public class Baggage {
    private final String id;
    private final String passenger;
    private final String flight;
    private final List<TrackingEvent> events = new ArrayList<>();

    public Baggage(String id, String passenger, String flight) {
        this.id = id;
        this.passenger = passenger;
        this.flight = flight;
    }

    public String getId() { return id; }
    public String getPassenger() { return passenger; }
    public String getFlight() { return flight; }
    public List<TrackingEvent> getEvents() { return events; }

    public void addEvent(TrackingEvent event) { events.add(event); }

    public EventType getLatestStatus() {
        if (events.isEmpty()) return null;
        return events.get(events.size() - 1).getType();
    }


}
