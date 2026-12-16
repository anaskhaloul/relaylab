package com.anaskhaloul.relaylab.repo;
import com.anaskhaloul.relaylab.domain.WebhookDelivery;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface DeliveryRepository extends JpaRepository<WebhookDelivery,Long> {
    boolean existsByEndpoint_IdAndIdempotencyKey(Long endpointId,String idempotencyKey);
    java.util.Optional<WebhookDelivery> findByEndpoint_IdAndIdempotencyKey(Long endpointId,String idempotencyKey);
    List<WebhookDelivery> findTop100ByOrderByCreatedAtDesc();
}
