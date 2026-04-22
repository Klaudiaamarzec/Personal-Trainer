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

    boolean existsByEvent_ItemIdAndUserId(Long eventId, Long userId);

    Optional<EventParticipation> findByEvent_ItemIdAndUserId(Long eventId, Long userId);

    List<EventParticipation> findByEvent_ItemIdAndStatus(Long eventId, EventParticipationStatus status);

    @Query("""
        SELECT ep.user
        FROM EventParticipation ep
        WHERE ep.event.itemId = :eventId
    """)
    List<User> findParticipantsByEventId(@Param("eventId") Long eventId);

    @Query("""
        SELECT ep.user
        FROM EventParticipation ep
        WHERE ep.event.itemId = :eventId
          AND ep.status = 'CONFIRMED'
    """)
    List<User> findConfirmedParticipants(@Param("eventId") Long eventId);
}
