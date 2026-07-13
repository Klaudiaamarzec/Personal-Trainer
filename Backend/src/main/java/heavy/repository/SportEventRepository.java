package heavy.repository;

import heavy.entity.SportEvent;
import heavy.enums.VisibilityType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface SportEventRepository extends JpaRepository<SportEvent, Long> {

    @Query("""
        SELECT e
        FROM SportEvent e
        WHERE (LOWER(e.item.title) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(e.item.description) LIKE LOWER(CONCAT('%', :search, '%')))
          AND (:organizerId IS NULL OR e.organizer.id = :organizerId)
          AND (:sportId IS NULL OR :sportId IN (SELECT s.id FROM e.eventSports s))
          AND (:visibility IS NULL OR e.visibility = :visibility)
          AND (:minPrice IS NULL OR e.item.price >= :minPrice)
          AND (:maxPrice IS NULL OR e.item.price <= :maxPrice)
          AND (:minPeopleLimit IS NULL OR e.peopleLimit >= :minPeopleLimit)
          AND (:maxPeopleLimit IS NULL OR e.peopleLimit <= :maxPeopleLimit)
          AND (:startDate IS NULL OR e.eventDate >= :startDate)
          AND (:endDate IS NULL OR e.eventDate <= :endDate)
        ORDER BY e.eventDate ASC
    """)
    Page<SportEvent> searchAdvanced(
            @Param("search") String search,
            @Param("organizerId") Long organizerId,
            @Param("sportId") Long sportId,
            @Param("visibility") VisibilityType visibility,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("minPeopleLimit") Integer minPeopleLimit,
            @Param("maxPeopleLimit") Integer maxPeopleLimit,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable
    );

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
          AND (:startDate IS NULL OR e.eventDate >= :startDate)
          AND (:endDate IS NULL OR e.eventDate <= :endDate)
        ORDER BY e.eventDate ASC
    """)
    Page<SportEvent> findEventsNearby(
            @Param("lat") BigDecimal lat,
            @Param("lng") BigDecimal lng,
            @Param("radius") double radiusKm,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable
    );
}
