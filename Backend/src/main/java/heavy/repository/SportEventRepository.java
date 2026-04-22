package heavy.repository;

import heavy.entity.SportEvent;
import heavy.enums.VisibilityType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface SportEventRepository extends JpaRepository<SportEvent, Long> {

    List<SportEvent> findByOrganizer_Id(Long organizerId);

    List<SportEvent> findByMapObject_Id(Long mapObjectId);

    List<SportEvent> findByEventDateAfter(LocalDateTime date);

    List<SportEvent> findByEventDateBefore(LocalDateTime date);

    List<SportEvent> findByEventSports_Id(Long sportId);

    List<SportEvent> findByParticipationList_User_Id(Long userId);

    List<SportEvent> findByVisibility(VisibilityType visibility);

    @Query("""
        SELECT e
        FROM SportEvent e
        WHERE (
            6371 * acos(
                cos(radians(:lat)) *
                cos(radians(e.mapObject.latitude)) *
                cos(radians(e.mapObject.longitude) - radians(:lng)) +
                sin(radians(:lat)) *
                sin(radians(e.mapObject.latitude))
            )
        ) <= :radius
    """)
    List<SportEvent> findEventsWithinRadius(
            @Param("lat") BigDecimal lat,
            @Param("lng") BigDecimal lng,
            @Param("radius") double radiusKm
    );
}
