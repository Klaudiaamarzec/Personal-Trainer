package heavy.repository;

import heavy.entity.TrainerPremium;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TrainerPremiumRepository extends JpaRepository<TrainerPremium, Long> {

    List<TrainerPremium> findByTrainer_UserIdOrderByEndDateDesc(Long trainerId);

    boolean existsByTrainer_UserId(Long trainerId);

    @Query("""
        SELECT tp
        FROM TrainerPremium tp
        WHERE tp.trainer.userId = :trainerId
          AND tp.endDate > CURRENT_TIMESTAMP
    """)
    Optional<TrainerPremium> findActiveSubscription(@Param("trainerId") Long trainerId);
}
