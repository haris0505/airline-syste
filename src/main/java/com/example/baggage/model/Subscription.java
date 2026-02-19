package com.example.baggage.model;

import com.example.baggage.enumeration.SubscriptionPackage;

import java.util.HashSet;
import java.util.Set;

public class Subscription {

    private SubscriptionPackage subscriptionPackage;
    private int apiCallsUsed;
    private Set<String> flightsRegistered;

    public Subscription(SubscriptionPackage subscriptionPackage) {
        this.subscriptionPackage = subscriptionPackage;
        this.apiCallsUsed = 0;
        this.flightsRegistered = new HashSet<>();
    }

    // check before allowing API call
    public boolean hasApiCallsRemaining() {
        return apiCallsUsed < subscriptionPackage.getApiCallLimit();
    }

    // check before allowing new flight
    public boolean hasFlightCapacityRemaining() {
        return flightsRegistered.size() < subscriptionPackage.getTotalFlights();
    }

    // check before allowing lost bag inquiry
    public boolean canInquireLostBags() {
        return subscriptionPackage.isCanInquireLostBags();
    }

    // increment after each API call
    public void incrementApiCalls() {
        apiCallsUsed++;
    }

    public void incrementFlights(String flightCode) {
        flightsRegistered.add(flightCode);
    }

    public SubscriptionPackage getSubscriptionPackage() {
        return subscriptionPackage;
    }



    public Set<String> getFlightsRegistered() {
        return flightsRegistered;
    }

    public boolean alreadyRegister(String flightCode){
        return flightsRegistered.contains(flightCode);
    }


    public boolean isTransferEnabled() {
        return subscriptionPackage.isTransferEnabled();
    }
}
