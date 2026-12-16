package com.anaskhaloul.relaylab.repo;
import com.anaskhaloul.relaylab.domain.DeliveryAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface AttemptRepository extends JpaRepository<DeliveryAttempt,Long> {
    List<DeliveryAttempt> findTop100ByOrderByAttemptedAtDesc();
    List<DeliveryAttempt> findByDelivery_IdOrderByAttemptNumberAsc(Long deliveryId);
    long countByResponseCode(int responseCode);
}
