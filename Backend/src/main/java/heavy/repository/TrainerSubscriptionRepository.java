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

    @Query(value = """
    SELECT *
    FROM trainer_subscription ts
    WHERE ts.trainer_id = :trainerId
      AND ts.end_date > CURRENT_TIMESTAMP
      AND ts.status = CAST('ACTIVE' AS subscription_status)
""", nativeQuery = true)
    List<TrainerSubscription> findActiveSubscriptionsByTrainer(@Param("trainerId") Long trainerId);

    @Query(value = """
    SELECT *
    FROM trainer_subscription ts
    WHERE ts.customer_id = :customerId
      AND ts.end_date > CURRENT_TIMESTAMP
      AND ts.status = CAST('ACTIVE' AS subscription_status)
""", nativeQuery = true)
    List<TrainerSubscription> findActiveSubscriptionsByCustomer(@Param("customerId") Long customerId);

    @Query(
            value = """
            SELECT *
            FROM trainer_subscription ts
            WHERE ts.trainer_id = COALESCE(:trainerId, ts.trainer_id)
              AND ts.customer_id = COALESCE(:customerId, ts.customer_id)
              AND ts.status = COALESCE(CAST(:#{#status?.name()} AS subscription_status), ts.status)
              AND ts.start_date >= COALESCE(:startDate, ts.start_date)
              AND ts.end_date <= COALESCE(:endDate, ts.end_date)
            ORDER BY ts.end_date DESC
            """,
            countQuery = """
            SELECT COUNT(*)
            FROM trainer_subscription ts
            WHERE ts.trainer_id = COALESCE(:trainerId, ts.trainer_id)
              AND ts.customer_id = COALESCE(:customerId, ts.customer_id)
              AND ts.status = COALESCE(CAST(:#{#status?.name()} AS subscription_status), ts.status)
              AND ts.start_date >= COALESCE(:startDate, ts.start_date)
              AND ts.end_date <= COALESCE(:endDate, ts.end_date)
            """,
            nativeQuery = true
    )
    Page<TrainerSubscription> searchAdvanced(
            @Param("trainerId") Long trainerId,
            @Param("customerId") Long customerId,
            @Param("status") SubscriptionStatus status,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable
    );
}
