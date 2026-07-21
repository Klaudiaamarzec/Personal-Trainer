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

    @Query(
            value = """
            SELECT se.*
            FROM sport_event se
            JOIN item i ON i.id = se.item_id
            WHERE (LOWER(i.title) LIKE LOWER(CONCAT('%', COALESCE(CAST(:search AS text), ''), '%'))
                   OR LOWER(COALESCE(i.description, '')) LIKE LOWER(CONCAT('%', COALESCE(CAST(:search AS text), ''), '%')))
              AND se.organizer_id = COALESCE(:organizerId, se.organizer_id)
              AND EXISTS (
                    SELECT 1
                    FROM event_sport es
                    WHERE es.sport_event_id = se.item_id
                      AND es.sport_id = COALESCE(:sportId, es.sport_id)
              )
              AND se.visibility = COALESCE(CAST(:#{#visibility?.name()} AS visibility_type), se.visibility)
              AND i.price >= COALESCE(:minPrice, i.price)
              AND i.price <= COALESCE(:maxPrice, i.price)
              AND se.people_limit >= COALESCE(:minPeopleLimit, se.people_limit)
              AND se.people_limit <= COALESCE(:maxPeopleLimit, se.people_limit)
              AND se.event_date >= COALESCE(:startDate, se.event_date)
              AND se.event_date <= COALESCE(:endDate, se.event_date)
            ORDER BY se.event_date ASC
            """,
            countQuery = """
            SELECT COUNT(*)
            FROM sport_event se
            JOIN item i ON i.id = se.item_id
            WHERE (LOWER(i.title) LIKE LOWER(CONCAT('%', COALESCE(CAST(:search AS text), ''), '%'))
                   OR LOWER(COALESCE(i.description, '')) LIKE LOWER(CONCAT('%', COALESCE(CAST(:search AS text), ''), '%')))
              AND se.organizer_id = COALESCE(:organizerId, se.organizer_id)
              AND EXISTS (
                    SELECT 1
                    FROM event_sport es
                    WHERE es.sport_event_id = se.item_id
                      AND es.sport_id = COALESCE(:sportId, es.sport_id)
              )
              AND se.visibility = COALESCE(CAST(:#{#visibility?.name()} AS visibility_type), se.visibility)
              AND i.price >= COALESCE(:minPrice, i.price)
              AND i.price <= COALESCE(:maxPrice, i.price)
              AND se.people_limit >= COALESCE(:minPeopleLimit, se.people_limit)
              AND se.people_limit <= COALESCE(:maxPeopleLimit, se.people_limit)
              AND se.event_date >= COALESCE(:startDate, se.event_date)
              AND se.event_date <= COALESCE(:endDate, se.event_date)
            """,
            nativeQuery = true
    )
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

    @Query(
            value = """
            SELECT se.*
            FROM sport_event se
            JOIN map_object mo ON mo.id = se.map_object_id
            WHERE (
                6371 * acos(
                    cos(radians(:lat)) *
                    cos(radians(mo.latitude)) *
                    cos(radians(mo.longitude) - radians(:lng)) +
                    sin(radians(:lat)) *
                    sin(radians(mo.latitude))
                )
            ) <= :radius
              AND se.event_date >= COALESCE(:startDate, se.event_date)
              AND se.event_date <= COALESCE(:endDate, se.event_date)
            ORDER BY se.event_date ASC
            """,
            countQuery = """
            SELECT COUNT(*)
            FROM sport_event se
            JOIN map_object mo ON mo.id = se.map_object_id
            WHERE (
                6371 * acos(
                    cos(radians(:lat)) *
                    cos(radians(mo.latitude)) *
                    cos(radians(mo.longitude) - radians(:lng)) +
                    sin(radians(:lat)) *
                    sin(radians(mo.latitude))
                )
            ) <= :radius
              AND se.event_date >= COALESCE(:startDate, se.event_date)
              AND se.event_date <= COALESCE(:endDate, se.event_date)
            """,
            nativeQuery = true
    )
    Page<SportEvent> findEventsNearby(
            @Param("lat") BigDecimal lat,
            @Param("lng") BigDecimal lng,
            @Param("radius") double radiusKm,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable
    );
}
