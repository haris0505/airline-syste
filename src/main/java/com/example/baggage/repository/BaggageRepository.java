package com.example.baggage.repository;

import com.example.baggage.model.Baggage;

import java.util.Optional;

public interface BaggageRepository {
    void save(Baggage b);
    Optional<Baggage> findById(String id);
}
