package com.anaskhaloul.relaylab.domain;

import javax.persistence.*;
import java.time.Instant;

@Entity
public class WebhookDelivery {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false,fetch=FetchType.LAZY) private WebhookEndpoint endpoint;
    @Column(nullable=false) private String eventType;
    @Column(nullable=false) private String payload;
    @Column(nullable=false) private String idempotencyKey;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private DeliveryStatus status;
    @Column(nullable=false) private int attempts;
    private Instant nextAttemptAt;
    @Column(nullable=false) private Instant createdAt;
    private Instant deliveredAt;
    protected WebhookDelivery() { }
    public WebhookDelivery(WebhookEndpoint endpoint,String eventType,String payload,String key){this.endpoint=endpoint;this.eventType=eventType;this.payload=payload;this.idempotencyKey=key;this.status=DeliveryStatus.PENDING;this.attempts=0;this.createdAt=Instant.now();}
    public Long getId(){return id;} public WebhookEndpoint getEndpoint(){return endpoint;} public String getEventType(){return eventType;} public String getPayload(){return payload;} public String getIdempotencyKey(){return idempotencyKey;} public DeliveryStatus getStatus(){return status;} public int getAttempts(){return attempts;} public Instant getNextAttemptAt(){return nextAttemptAt;} public Instant getCreatedAt(){return createdAt;} public Instant getDeliveredAt(){return deliveredAt;}
    public void recordAttempt(boolean success){attempts++;if(success){status=DeliveryStatus.DELIVERED;deliveredAt=Instant.now();nextAttemptAt=null;}else if(attempts>=5){status=DeliveryStatus.FAILED;nextAttemptAt=null;}else{status=DeliveryStatus.RETRYING;long delay=Math.min(60,5L*(1L<<(attempts-1)));nextAttemptAt=Instant.now().plusSeconds(delay);}}
    public void rescheduleNow(){if(status==DeliveryStatus.FAILED){status=DeliveryStatus.PENDING;}if(status==DeliveryStatus.RETRYING||status==DeliveryStatus.PENDING){nextAttemptAt=Instant.now();}}
}
