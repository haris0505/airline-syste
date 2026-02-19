package com.example.baggage.formatter;

import com.example.baggage.enumeration.SubscriptionPackage;
import com.example.baggage.model.Baggage;
import com.example.baggage.enumeration.EventType;
import com.example.baggage.model.TrackingEvent;

public class JsonFormatter implements ReportFormatter {

    private final SubscriptionPackage subscriptionPackage;


    public JsonFormatter(SubscriptionPackage subscriptionPackage) {
        this.subscriptionPackage = subscriptionPackage;
    }

    // default constructor for backward compatibility

    public JsonFormatter() {
        this(SubscriptionPackage.TIER_1);
    }

    @Override
    public String format(Baggage b) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"baggageId\":\"").append(b.getId()).append("\", ");
        sb.append("\"passenger\":\"").append(b.getPassenger()).append("\", ");
        sb.append("\"flight\":\"").append(b.getFlight()).append("\", ");
        EventType status = b.getLatestStatus();
        sb.append("\"status\":\"").append(status == null ? "UNKNOWN" : status.name()).append("\", ");
        sb.append("\"events\": [");
        boolean first = true;
        for (TrackingEvent e : b.getEvents()) {
            if (!first) sb.append(", ");
            first = false;
            sb.append("{\"timestamp\":\"").append(e.getTimestamp())
                    .append("\",\"type\":\"").append(e.getType().name())
                    .append("\",\"location\":\"").append(e.getLocation()).append("\"}");
        }
        sb.append("],");
        sb.append("\"integrationInfo\": {");
        sb.append("\"tier\":\"").append(subscriptionPackage.name()).append("\", ");
        sb.append("\"apiCallLimit\":").append(subscriptionPackage.getApiCallLimit()).append(", ");
        sb.append("\"totalFlights\":").append(subscriptionPackage.getTotalFlights()).append(", ");
        sb.append("\"canInquireLostBags\":").append(subscriptionPackage.isCanInquireLostBags()).append(", ");
        sb.append("\"transferEnabled\":").append(subscriptionPackage.isTransferEnabled());
        sb.append("}");
        sb.append("}");
        return sb.toString();
    }
}
