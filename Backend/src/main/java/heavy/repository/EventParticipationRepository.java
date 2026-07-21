package heavy.repository;

import heavy.entity.EventParticipation;
import heavy.entity.User;
import heavy.enums.EventParticipationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EventParticipationRepository extends JpaRepository<EventParticipation, Long> {

    List<EventParticipation> findByUser_Id(Long userId);

    List<EventParticipation> findByEvent_ItemId(Long eventId);

    Optional<EventParticipation> findByEvent_ItemIdAndUserId(Long eventId, Long userId);

    @Query(value = """
    SELECT *
    FROM event_participation ep
    WHERE ep.event_id = :eventId
      AND ep.status = CAST(:#{#status.name()} AS event_participation_status)
""", nativeQuery = true)
    List<EventParticipation> findByEvent_ItemIdAndStatus(@Param("eventId") Long eventId, @Param("status") EventParticipationStatus status);

    @Query("""
        SELECT ep.user
        FROM EventParticipation ep
        WHERE ep.event.itemId = :eventId
    """)
    List<User> findParticipantsByEventId(@Param("eventId") Long eventId);

    @Query(value = """
    SELECT ep.*
    FROM event_participation ep
    WHERE ep.event_id = :eventId
      AND ep.status = CAST('TAKE_PART' AS event_participation_status)
""", nativeQuery = true)
    List<EventParticipation> findConfirmedParticipationRows(@Param("eventId") Long eventId);

    default List<User> findConfirmedParticipants(Long eventId) {
        return findConfirmedParticipationRows(eventId)
                .stream()
                .map(EventParticipation::getUser)
                .toList();
    }
}
