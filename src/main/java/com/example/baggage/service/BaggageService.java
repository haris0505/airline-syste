package com.example.baggage.service;

import com.example.baggage.enumeration.EventType;
import com.example.baggage.formatter.ReportFormatter;
import com.example.baggage.model.Baggage;
import com.example.baggage.formatter.JsonFormatter;
import com.example.baggage.model.TrackingEvent;
import com.example.baggage.repository.BaggageRepository;

public class BaggageService {
    private final BaggageRepository baggageRepository;

    public BaggageService(BaggageRepository baggageRepository) {
        this.baggageRepository = baggageRepository;
    }

    public void register(Baggage b) {
        baggageRepository.save(b);
    }

    public void addEvent(String baggageId, TrackingEvent event) {
        baggageRepository.findById(baggageId).ifPresent(b -> b.addEvent(event));
    }

    public String report(String baggageId, ReportFormatter formatter) {
        return baggageRepository.findById(baggageId).map(formatter::format).orElse("");
    }

    public Baggage findById(String baggageId) {
        return baggageRepository.findById(baggageId)
                .orElseThrow(() -> new RuntimeException("Baggage not found: " + baggageId));
    }

}
