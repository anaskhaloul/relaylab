package com.anaskhaloul.relaylab.domain;

import javax.persistence.*;
import java.time.Instant;

@Entity
public class WebhookEndpoint {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String name;
    @Column(nullable=false) private String eventFilter;
    @Column(nullable=false) private int reliability;
    @Column(nullable=false) private boolean enabled;
    @Column(nullable=false) private Instant createdAt;
    protected WebhookEndpoint() { }
    public WebhookEndpoint(String name,String eventFilter,int reliability,boolean enabled) { this.name=name;this.eventFilter=eventFilter;this.reliability=reliability;this.enabled=enabled;this.createdAt=Instant.now(); }
    public Long getId(){return id;} public String getName(){return name;} public String getEventFilter(){return eventFilter;} public int getReliability(){return reliability;} public boolean isEnabled(){return enabled;} public Instant getCreatedAt(){return createdAt;}
    public void toggle(){enabled=!enabled;}
}
