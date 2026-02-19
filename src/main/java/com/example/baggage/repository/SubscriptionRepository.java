package com.example.baggage.repository;

import com.example.baggage.model.Subscription;

import java.util.Optional;

public interface SubscriptionRepository {
    void save(String airportCode, Subscription subscription);
    Optional<Subscription> findByAirportCode(String airportCode);
}
