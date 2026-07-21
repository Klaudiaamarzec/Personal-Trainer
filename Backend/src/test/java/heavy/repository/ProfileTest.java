package heavy.repository;

import heavy.entity.SportsFacility;
import heavy.entity.User;
import heavy.enums.UserRole;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ProfileTest {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private TrainerRepository trainerRepository;
    @Autowired
    private SportsFacilityRepository sportsFacilityRepository;

    @Test
    void shouldFindUserByUsernameAndEmailAndRole() {
        assertThat(userRepository.findByUserName("john_doe")).isPresent();
        assertThat(userRepository.findByEmail("anna@example.com")).isPresent();
        assertThat(userRepository.findByRole(UserRole.TRAINER)).hasSize(7);
    }

    @Test
    void shouldFindCustomerByUserId() {
        assertThat(customerRepository.findByUser_Id(1L)).isPresent();
        assertThat(customerRepository.existsByUser_Id(1L)).isTrue();
        assertThat(customerRepository.existsByUser_Id(9999L)).isFalse();
    }

    @Test
    void shouldResolveTrainerQueries() {
        assertThat(trainerRepository.findByUser_Id(3L)).isPresent();
        assertThat(trainerRepository.existsByUser_Id(3L)).isTrue();
        assertThat(trainerRepository.existsByUser_Id(9999L)).isFalse();
        assertThat(trainerRepository.findCertifiedTrainers()).hasSize(7);

        var topRated = trainerRepository.findTopRatedTrainers(PageRequest.of(0, 3));
        assertThat(topRated.getTotalElements()).isEqualTo(7);
        assertThat(topRated.getContent().getFirst().getRatingAverage()).isGreaterThanOrEqualTo(4.9f);
    }

    @Test
    void shouldSearchTrainerAdvanced() {
        var result = userRepository.searchAdvanced(
                "coach",
                "TRAINER",
                "Poland",
                "Szczecin",
                true,
                5,
                10,
                4.7f,
                null,
                PageRequest.of(0, 10)
        );

        assertThat(result.getContent())
                .extracting(User::getId)
                .contains(3L, 16L);
        assertThat(result.getContent())
                .extracting(User::getRole)
                .containsOnly(UserRole.TRAINER);
    }

    @Test
    void shouldFindSportsFacilityByUserAndSearchAdvanced() {
        assertThat(sportsFacilityRepository.findByUser_Id(5L)).isPresent();

        var search = userRepository.searchAdvanced(
                "gym",
                "SPORTS_FACILITY",
                null,
                null,
                null,
                null,
                null,
                null,
                "gym",
                PageRequest.of(0, 10)
        );
        assertThat(search.getTotalElements()).isGreaterThanOrEqualTo(1);
        assertThat(search.getContent())
                .extracting(User::getRole)
                .containsOnly(UserRole.SPORTS_FACILITY);

        var nearby = sportsFacilityRepository.findNearby(
                java.math.BigDecimal.ZERO,
                java.math.BigDecimal.ZERO,
                20_000.0,
                PageRequest.of(0, 10)
        );
        assertThat(nearby.getContent()).extracting(SportsFacility::getUserId).contains(5L, 10L, 15L, 18L);
    }
}
