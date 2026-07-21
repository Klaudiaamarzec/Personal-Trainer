package heavy.repository;

import heavy.enums.SubscriptionStatus;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class SubscriptionTest {

    @Autowired
    private TrainerPremiumRepository trainerPremiumRepository;
    @Autowired
    private TrainerSubscriptionRepository trainerSubscriptionRepository;
    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldResolveTrainerPremiumQueries() {
        assertThat(trainerPremiumRepository.findByTrainer_UserIdOrderByEndDateDesc(3L)).hasSize(1);
        assertThat(trainerPremiumRepository.existsByTrainer_UserId(3L)).isTrue();
        assertThat(trainerPremiumRepository.findActiveSubscription(3L)).isPresent();
    }

    @Test
    void shouldResolveTrainerSubscriptionQueriesIncludingActive() {
        assertThat(trainerSubscriptionRepository.findByTrainer_UserId(4L)).hasSize(1);
        assertThat(trainerSubscriptionRepository.findByCustomer_UserId(14L)).hasSize(1);
        assertThat(trainerSubscriptionRepository.existsByTrainer_UserIdAndCustomer_UserId(8L, 14L)).isTrue();
        assertThat(trainerSubscriptionRepository.findByTrainer_UserIdAndCustomer_UserId(4L, 2L)).isPresent();

        Long customerId = 12L;
        LocalDateTime startDate = LocalDateTime.now().minusDays(1);
        LocalDateTime endDate = LocalDateTime.now().plusDays(30);

        entityManager.createNativeQuery("""
                INSERT INTO trainer_subscription(trainer_id, customer_id, start_date, end_date, status)
                VALUES (:trainerId, :customerId, :startDate, :endDate, CAST('ACTIVE' AS subscription_status))
                """)
                .setParameter("trainerId", 3L)
                .setParameter("customerId", customerId)
                .setParameter("startDate", startDate)
                .setParameter("endDate", endDate)
                .executeUpdate();

        assertThat(trainerSubscriptionRepository.findActiveSubscriptionsByTrainer(3L)).isNotEmpty();
        assertThat(trainerSubscriptionRepository.findActiveSubscriptionsByCustomer(customerId)).isNotEmpty();

        var advanced = trainerSubscriptionRepository.searchAdvanced(
                3L,
                customerId,
                SubscriptionStatus.ACTIVE,
                LocalDateTime.now().minusDays(5),
                LocalDateTime.now().plusDays(40),
                PageRequest.of(0, 10)
        );
        assertThat(advanced.getTotalElements()).isGreaterThanOrEqualTo(1);
    }
}
