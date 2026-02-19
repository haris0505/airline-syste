package com.example.baggage;

import com.example.baggage.enumeration.EventType;
import com.example.baggage.enumeration.SubscriptionPackage;
import com.example.baggage.model.Baggage;
import com.example.baggage.model.Subscription;
import com.example.baggage.model.TrackingEvent;
import com.example.baggage.integrations.MockAirportIntegration;
import com.example.baggage.repository.BaggageRepository;
import com.example.baggage.repository.SubscriptionRepository;
import com.example.baggage.service.BaggageService;
import com.example.baggage.service.SubscriptionService;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class BaggageServiceTest {
    static class InMemoryRepo implements BaggageRepository {
        private final Map<String, Baggage> map = new HashMap<>();
        @Override public void save(Baggage b) { map.put(b.getId(), b); }
        @Override public Optional<Baggage> findById(String id) { return Optional.ofNullable(map.get(id)); }
    }


    static class InMemorySubscriptionRepo implements SubscriptionRepository{

        private final HashMap<String,Subscription> subscriptions = new HashMap<>();

        @Override
        public void save(String airportCode, Subscription subscription) {
            subscriptions.put(airportCode, subscription);
        }

        @Override
        public Optional<Subscription> findByAirportCode(String airportCode) {
            return Optional.ofNullable(subscriptions.get(airportCode));
        }
    }


    private BaggageService baggageService;
    private SubscriptionService subscriptionService;
    private MockAirportIntegration airport;

    @Before
    public void setUp() {
        baggageService = new BaggageService(new InMemoryRepo());
        subscriptionService = new SubscriptionService(new InMemorySubscriptionRepo());
        airport = new MockAirportIntegration(baggageService, subscriptionService);

        baggageService.register(new Baggage("BG200", "Alice", "BA200"));
        baggageService.register(new Baggage("BG300", "Bob", "EK100"));
    }



    @Test
    public void testPushEventAndQueryJson() {
        airport.registerSubscription("JFK", SubscriptionPackage.TIER_1);

        airport.pushEvent("JFK", "BA200",
                new TrackingEvent("2025-11-01T06:00", EventType.CHECKED_IN, "Terminal 2"), "BG200");
        airport.pushEvent("JFK", "BA200",
                new TrackingEvent("2025-11-01T07:10", EventType.LOADED, "Gate B4"), "BG200");

        String json = airport.queryBaggageStatus("JFK", "BG200", "json");

        assertTrue(json.contains("\"baggageId\":\"BG200\""));
        assertTrue(json.contains("\"passenger\":\"Alice\""));
        assertTrue(json.contains("\"flight\":\"BA200\""));
        assertTrue(json.contains("CHECKED_IN"));
        assertTrue(json.contains("LOADED"));
        assertTrue(json.contains("\"status\":\"LOADED\""));
        assertTrue(json.contains("\"integrationInfo\""));
    }

    @Test
    public void testQueryPlainTextFormat() {
        airport.registerSubscription("JFK", SubscriptionPackage.TIER_1);

        airport.pushEvent("JFK", "BA200",
                new TrackingEvent("2025-11-01T06:00", EventType.CHECKED_IN, "Terminal 2"), "BG200");

        String result = airport.queryBaggageStatus("JFK", "BG200", "plaintext");

        assertTrue(result.contains("Baggage ID: BG200"));
        assertTrue(result.contains("Passenger: Alice"));
        assertTrue(result.contains("Flight: BA200"));
        assertTrue(result.contains("Status: CHECKED_IN"));
    }

    @Test
    public void testAirportIntegrationAndJson() {

        InMemorySubscriptionRepo subscriptionRepo = new InMemorySubscriptionRepo();

        SubscriptionService subscriptionService=new SubscriptionService(subscriptionRepo);


        InMemoryRepo repo = new InMemoryRepo();
        BaggageService baggageService = new BaggageService(repo);
        Baggage b = new Baggage("BG200","Alice","BA200");
        repo.save(b);


        MockAirportIntegration airport = new MockAirportIntegration(baggageService,subscriptionService);

        airport.registerSubscription("JFK",SubscriptionPackage.TIER_1);


        airport.pushEvent("JFK","BA200",new TrackingEvent("2025-11-01T06:00", EventType.CHECKED_IN, "Terminal 2"), "BG200");
        airport.pushEvent("JFK","BA200",new TrackingEvent("2025-11-01T07:10", EventType.LOADED, "Gate B4"), "BG200");

        String json = airport.queryBaggageStatus("JFK","BG200","json");
        assertTrue(json.contains("\"baggageId\":\"BG200\""));
        assertTrue(json.contains("CHECKED_IN"));
        assertTrue(json.contains("LOADED"));
    }


    @Test
    public void testSameFlightPushedTwice_countsOnce() {
        airport.registerSubscription("JFK", SubscriptionPackage.TIER_1);

        // same flight pushed twice
        airport.pushEvent("JFK", "BA200",
                new TrackingEvent("2025-11-01T06:00", EventType.CHECKED_IN, "Terminal 2"), "BG200");
        airport.pushEvent("JFK", "BA200",
                new TrackingEvent("2025-11-01T07:10", EventType.LOADED, "Gate B4"), "BG200");

        Subscription sub = subscriptionService.getSubscription("JFK");
        assertEquals(1, sub.getFlightsRegistered().size()); // only 1 unique flight
    }

    @Test
    public void testDifferentFlights_countSeparately() {
        airport.registerSubscription("JFK", SubscriptionPackage.TIER_1);

        airport.pushEvent("JFK", "BA200",
                new TrackingEvent("2025-11-01T06:00", EventType.CHECKED_IN, "Terminal 2"), "BG200");
        airport.pushEvent("JFK", "EK100",
                new TrackingEvent("2025-11-01T07:00", EventType.CHECKED_IN, "Terminal 3"), "BG300");

        Subscription sub = subscriptionService.getSubscription("JFK");
        assertEquals(2, sub.getFlightsRegistered().size()); // 2 unique flights
    }

    @Test(expected = RuntimeException.class)
    public void testFlightCapacityExceeded_Tier1() {
        airport.registerSubscription("JFK", SubscriptionPackage.TIER_1);

        // Exhaust all 15 Tier 1 flight slots directly
        Subscription sub = subscriptionService.getSubscription("JFK");
        for (int i = 0; i < 15; i++) {
            sub.incrementFlights("FL" + i);
        }

        // New flight should be rejected
        airport.pushEvent("JFK", "NEW_FLIGHT",
                new TrackingEvent("2025-11-01T06:00", EventType.CHECKED_IN, "Terminal 2"), "BG200");
    }

    @Test(expected = RuntimeException.class)
    public void testFlightCapacityExceeded_Tier2() {
        airport.registerSubscription("LHR", SubscriptionPackage.TIER_2);

        Subscription sub = subscriptionService.getSubscription("LHR");
        for (int i = 0; i < 25; i++) {
            sub.incrementFlights("FL" + i);
        }

        airport.pushEvent("LHR", "NEW_FLIGHT",
                new TrackingEvent("2025-11-01T06:00", EventType.CHECKED_IN, "Terminal 1"), "BG200");
    }


    @Test(expected = RuntimeException.class)
    public void testApiCallLimitExceeded_Tier1() {
        airport.registerSubscription("JFK", SubscriptionPackage.TIER_1);

        Subscription sub = subscriptionService.getSubscription("JFK");
        for (int i = 0; i < 10_000; i++) {
            sub.incrementApiCalls();
        }

        airport.queryBaggageStatus("JFK", "BG200", "json");
    }

    @Test(expected = RuntimeException.class)
    public void testNoSubscription_shouldReject() {
        // DXB never registered
        airport.pushEvent("DXB", "EK100",
                new TrackingEvent("2025-11-01T06:00", EventType.CHECKED_IN, "Terminal 3"), "BG200");
    }

}
