package com.example.baggage.integrations;

import com.example.baggage.model.Subscription;
import com.example.baggage.model.TrackingEvent;

public interface AirportIntegration {


    void pushEvent(String airportCode,String flightNumber, TrackingEvent event, String baggageId);
    String queryBaggageStatus(String airportCode,String baggageId,String format);
}
