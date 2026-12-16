package com.anaskhaloul.relaylab.domain;

import javax.persistence.*;
import java.time.Instant;

@Entity
public class DeliveryAttempt {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false,fetch=FetchType.LAZY) private WebhookDelivery delivery;
    @Column(nullable=false) private int attemptNumber;
    @Column(nullable=false) private int responseCode;
    @Column(nullable=false) private String outcome;
    @Column(nullable=false) private Instant attemptedAt;
    protected DeliveryAttempt() { }
    public DeliveryAttempt(WebhookDelivery delivery,int number,int code,String outcome){this.delivery=delivery;this.attemptNumber=number;this.responseCode=code;this.outcome=outcome;this.attemptedAt=Instant.now();}
    public Long getId(){return id;} public WebhookDelivery getDelivery(){return delivery;} public int getAttemptNumber(){return attemptNumber;} public int getResponseCode(){return responseCode;} public String getOutcome(){return outcome;} public Instant getAttemptedAt(){return attemptedAt;}
}
