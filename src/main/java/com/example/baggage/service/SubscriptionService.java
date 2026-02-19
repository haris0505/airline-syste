package com.example.baggage.service;

import com.example.baggage.enumeration.SubscriptionPackage;
import com.example.baggage.model.Subscription;
import com.example.baggage.repository.SubscriptionRepository;

public class SubscriptionService {
    private final SubscriptionRepository subscriptionRepository;

    public SubscriptionService(SubscriptionRepository subscriptionRepository) {
        this.subscriptionRepository = subscriptionRepository;
    }

    public Subscription getSubscription(String airportCode) {

        return subscriptionRepository.findByAirportCode(airportCode)
                .orElseThrow(() -> new RuntimeException("No subscription found"));
    }

    public void validateApiCall(String airportCode) {
        Subscription sub = getSubscription(airportCode);
        if (!sub.hasApiCallsRemaining())
            throw new RuntimeException("API call limit exceeded");

        sub.incrementApiCalls();
    }


    public void register(String airportCode,SubscriptionPackage subscriptionPackage) {
        Subscription sub = new  Subscription(subscriptionPackage);
        subscriptionRepository.save(airportCode,sub);
    }

    public void validateFlightCapacity(String airportCode,String flightNumber) {
        Subscription sub = getSubscription(airportCode);

        if(sub.alreadyRegister(flightNumber)){
            return;
        }
        if (!sub.hasFlightCapacityRemaining())
            throw new RuntimeException("Flight capacity limit exceeded");

        sub.incrementFlights(flightNumber);
    }


    public void canInquireLostBags(String airportCode){
        Subscription sub = getSubscription(airportCode);


        if(!sub.canInquireLostBags()){
            throw new RuntimeException(
                    "Tier " + sub.getSubscriptionPackage() + " cannot inquire on lost bags."
            );
        }
    }


}
