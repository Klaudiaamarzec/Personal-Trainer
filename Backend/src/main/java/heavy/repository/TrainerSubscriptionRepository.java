package heavy.repository;

import heavy.entity.TrainerSubscription;
import heavy.enums.SubscriptionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TrainerSubscriptionRepository extends JpaRepository<TrainerSubscription, Long> {

    List<TrainerSubscription> findByTrainer_UserId(Long trainerId);

    List<TrainerSubscription> findByCustomer_UserId(Long customerId);

    boolean existsByTrainer_UserIdAndCustomer_UserId(Long trainerId, Long customerId);

    Optional<TrainerSubscription> findByTrainer_UserIdAndCustomer_UserId(Long trainerId, Long customerId);

    @Query("""
        SELECT ts
        FROM TrainerSubscription ts
        WHERE ts.trainer.userId = :trainerId
          AND ts.endDate > CURRENT_TIMESTAMP
          AND ts.status = 'ACTIVE'
    """)
    List<TrainerSubscription> findActiveSubscriptionsByTrainer(@Param("trainerId") Long trainerId);

    @Query("""
        SELECT ts
        FROM TrainerSubscription ts
        WHERE ts.customer.userId = :customerId
          AND ts.endDate > CURRENT_TIMESTAMP
          AND ts.status = 'ACTIVE'
    """)
    List<TrainerSubscription> findActiveSubscriptionsByCustomer(@Param("customerId") Long customerId);

    @Query("""
        SELECT ts
        FROM TrainerSubscription ts
        WHERE (:trainerId IS NULL OR ts.trainer.userId = :trainerId)
          AND (:customerId IS NULL OR ts.customer.userId = :customerId)
          AND (:status IS NULL OR ts.status = :status)
          AND (:startDate IS NULL OR ts.startDate >= :startDate)
          AND (:endDate IS NULL OR ts.endDate <= :endDate)
        ORDER BY ts.endDate DESC
    """)
    Page<TrainerSubscription> searchAdvanced(
            @Param("trainerId") Long trainerId,
            @Param("customerId") Long customerId,
            @Param("status") SubscriptionStatus status,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable
    );
}
