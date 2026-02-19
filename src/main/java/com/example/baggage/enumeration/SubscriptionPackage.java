package com.example.baggage.enumeration;

public enum SubscriptionPackage {

    TIER_1(10_000, false, false, 15),
    TIER_2(20_000, false, true, 25),
    TIER_3(50_000, false, true, 50);

    private final int apiCallLimit;
    private final boolean transferEnabled;
    private final boolean canInquireLostBags;
    private final int totalFlights;

    SubscriptionPackage(int apiCallLimit, boolean transferEnabled,
                        boolean canInquireLostBags, int totalFlights) {
        this.apiCallLimit = apiCallLimit;
        this.transferEnabled = transferEnabled;
        this.canInquireLostBags = canInquireLostBags;
        this.totalFlights = totalFlights;
    }

    public int getApiCallLimit() {
        return apiCallLimit;
    }

    public boolean isTransferEnabled() {
        return transferEnabled;
    }

    public boolean isCanInquireLostBags() {
        return canInquireLostBags;
    }

    public int getTotalFlights() {
        return totalFlights;
    }

}
