package com.anaskhaloul.relaylab.repo;
import com.anaskhaloul.relaylab.domain.WebhookEndpoint;
import org.springframework.data.jpa.repository.JpaRepository;
public interface EndpointRepository extends JpaRepository<WebhookEndpoint,Long> { }
