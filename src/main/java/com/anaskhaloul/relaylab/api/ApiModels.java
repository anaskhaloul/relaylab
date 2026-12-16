package com.anaskhaloul.relaylab.api;

import com.anaskhaloul.relaylab.domain.*;
import java.time.Instant;
import java.util.List;
import java.util.Map;

public final class ApiModels {
    private ApiModels() { }
    public static class EventInput { public String eventType; public String idempotencyKey; public Map<String,Object> payload; }
    public static class EndpointView {
        public Long id; public String name,eventFilter; public int reliability; public boolean enabled;
        public EndpointView(WebhookEndpoint e){id=e.getId();name=e.getName();eventFilter=e.getEventFilter();reliability=e.getReliability();enabled=e.isEnabled();}
    }
    public static class DeliveryView {
        public Long id,endpointId; public String endpoint,eventType,idempotencyKey,status,payload; public int attempts; public Instant createdAt,nextAttemptAt,deliveredAt; public List<AttemptView> history;
        public DeliveryView(WebhookDelivery d,List<DeliveryAttempt> a){id=d.getId();endpointId=d.getEndpoint().getId();endpoint=d.getEndpoint().getName();eventType=d.getEventType();idempotencyKey=d.getIdempotencyKey();status=d.getStatus().name();payload=d.getPayload();attempts=d.getAttempts();createdAt=d.getCreatedAt();nextAttemptAt=d.getNextAttemptAt();deliveredAt=d.getDeliveredAt();history=a.stream().map(AttemptView::new).collect(java.util.stream.Collectors.toList());}
    }
    public static class AttemptView {
        public int number,responseCode; public String outcome; public Instant attemptedAt;
        public AttemptView(DeliveryAttempt a){number=a.getAttemptNumber();responseCode=a.getResponseCode();outcome=a.getOutcome();attemptedAt=a.getAttemptedAt();}
    }
    public static class DashboardView { public long endpoints,activeEndpoints,deliveries,delivered,failed,retrying,successRate; public List<EndpointView> endpointList; public List<DeliveryView> recent; }
}
