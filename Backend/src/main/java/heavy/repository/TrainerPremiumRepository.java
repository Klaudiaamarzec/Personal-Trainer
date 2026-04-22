package heavy.repository;

import heavy.entity.TrainerPremium;
import heavy.enums.SubscriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TrainerPremiumRepository extends JpaRepository<TrainerPremium, Long> {

    Optional<TrainerPremium> findByTrainer_UserId(Long trainerId);

    List<TrainerPremium> findByEndDateAfter(LocalDateTime now);

    boolean existsByTrainer_UserId(Long trainerId);

    @Query("""
    SELECT tp
    FROM TrainerPremium tp
    WHERE tp.trainer.userId = :trainerId
      AND tp.endDate > CURRENT_TIMESTAMP
""")
    Optional<TrainerPremium> findActiveSubscription(@Param("trainerId") Long trainerId);
}
