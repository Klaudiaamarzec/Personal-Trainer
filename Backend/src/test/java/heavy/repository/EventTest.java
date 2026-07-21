package heavy.repository;

import heavy.entity.SportEvent;
import heavy.enums.EventParticipationStatus;
import heavy.enums.VisibilityType;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class EventTest {

    @Autowired
    private SportEventRepository sportEventRepository;
    @Autowired
    private EventParticipationRepository eventParticipationRepository;
    @Autowired
    private SportRepository sportRepository;
    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldResolveSportEventAdvancedAndNearbyQueries() {
        var advanced = sportEventRepository.searchAdvanced(
                "Challenge",
                13L,
                7L,
                VisibilityType.PUBLIC,
                new BigDecimal("50.00"),
                new BigDecimal("120.00"),
                40,
                60,
                LocalDateTime.of(2026, 7, 1, 0, 0),
                LocalDateTime.of(2026, 7, 31, 23, 59),
                PageRequest.of(0, 10)
        );
        assertThat(advanced.getTotalElements()).isEqualTo(1);
        assertThat(advanced.getContent().getFirst().getItemId()).isEqualTo(6L);

        var nearby = sportEventRepository.findEventsNearby(
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                20_000.0,
                null,
                null,
                PageRequest.of(0, 10)
        );
        assertThat(nearby.getContent())
                .extracting(SportEvent::getItemId)
                .contains(5L, 6L, 7L);
    }

    @Test
    void shouldResolveEventParticipationQueries() {
        assertThat(eventParticipationRepository.findByUser_Id(7L)).hasSize(3);
        assertThat(eventParticipationRepository.findByEvent_ItemId(5L)).hasSize(3);
        assertThat(eventParticipationRepository.findByEvent_ItemIdAndUserId(5L, 2L)).isPresent();
        assertThat(eventParticipationRepository.findByEvent_ItemIdAndStatus(7L, EventParticipationStatus.INTERESTED))
                .hasSize(5);
        assertThat(eventParticipationRepository.findParticipantsByEventId(6L)).hasSize(4);
    }

    @Test
    void shouldResolveConfirmedParticipantsAfterAddingTakePartRecord() {
        entityManager.createNativeQuery("""
                INSERT INTO event_participation(event_id, user_id, status)
                VALUES (:eventId, :userId, CAST('TAKE_PART' AS event_participation_status))
                ON CONFLICT (event_id, user_id) DO UPDATE SET status = EXCLUDED.status
                """)
                .setParameter("eventId", 5L)
                .setParameter("userId", 1L)
                .executeUpdate();

        assertThat(eventParticipationRepository.findConfirmedParticipants(5L))
                .extracting(u -> u.getId())
                .contains(1L);
    }

    @Test
    void shouldResolveSportRepositoryQueries() {
        assertThat(sportRepository.findByUsers_Id(3L)).hasSize(4);
        assertThat(sportRepository.findByEvents_ItemId(6L)).hasSize(5);

        var yoga = sportRepository.searchByName("Yoga");
        assertThat(yoga).isNotEmpty();
        assertThat(yoga).extracting(s -> s.getName().toLowerCase()).allMatch(n -> n.contains("yoga"));
    }
}
