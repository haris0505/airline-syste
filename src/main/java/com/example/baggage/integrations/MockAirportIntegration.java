package com.example.baggage.integrations;

import com.example.baggage.enumeration.EventType;
import com.example.baggage.enumeration.SubscriptionPackage;
import com.example.baggage.formatter.PlainTextFormatter;
import com.example.baggage.formatter.ReportFormatter;
import com.example.baggage.model.Baggage;
import com.example.baggage.model.Subscription;
import com.example.baggage.model.TrackingEvent;
import com.example.baggage.formatter.JsonFormatter;
import com.example.baggage.service.BaggageService;
import com.example.baggage.service.SubscriptionService;

public class MockAirportIntegration implements AirportIntegration {
    private final BaggageService baggageService;
    private final SubscriptionService subscriptionService;


    public MockAirportIntegration(BaggageService baggageService, SubscriptionService subscriptionService) { this.baggageService = baggageService;
        this.subscriptionService = subscriptionService;
    }


    public void registerSubscription(String airportCode,SubscriptionPackage subscription) {
        subscriptionService.register(airportCode,subscription);
    }


    @Override
    public void pushEvent(String airportCode, String flightNumber,TrackingEvent event, String baggageId) {
        subscriptionService.validateApiCall(airportCode);


        if (event.getType() == EventType.TRANSFERRED) {
            throw new RuntimeException("Bag transfers are not supported for any subscription tier");
        }

        subscriptionService.validateFlightCapacity(airportCode, flightNumber);




        baggageService.addEvent(baggageId, event);
    }

    @Override
    public String queryBaggageStatus(String airportCode, String baggageId,String format) {

        Subscription subscription=subscriptionService.getSubscription(airportCode);
        subscriptionService.validateApiCall(airportCode);

        Baggage baggage =baggageService.findById(baggageId);
        EventType latestStatus =baggage.getLatestStatus();

        if(EventType.LOST.equals(latestStatus)) {
            subscriptionService.canInquireLostBags(airportCode);
        }


        return baggageService.report(baggageId, getReportFormatter(format,subscription.getSubscriptionPackage()));
    }


    public ReportFormatter getReportFormatter(String format,SubscriptionPackage subscriptionPackage) {

        if(format.equals("json")) {
            return new JsonFormatter(subscriptionPackage);
        }

        return new PlainTextFormatter();
    }

}
