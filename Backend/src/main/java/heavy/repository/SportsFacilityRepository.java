package heavy.repository;

import heavy.entity.SportsFacility;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;

public interface SportsFacilityRepository extends JpaRepository<SportsFacility, Long> {

    Optional<SportsFacility> findByUser_Id(Long userId);

//    @Query(
//            value = """
//            SELECT sf.*
//            FROM sports_facility sf
//            JOIN users u ON u.id = sf.user_id
//            LEFT JOIN map_object mo ON mo.id = sf.map_object_id
//            WHERE (LOWER(sf.name) LIKE LOWER(CONCAT('%', CAST(:search AS text), '%'))
//                   OR LOWER(COALESCE(sf.description, '')) LIKE LOWER(CONCAT('%', CAST(:search AS text), '%'))
//                   OR LOWER(u.username) LIKE LOWER(CONCAT('%', CAST(:search AS text), '%'))
//                   OR LOWER(u.email) LIKE LOWER(CONCAT('%', CAST(:search AS text), '%')))
//              AND (:minRating IS NULL OR sf.rating_average >= :minRating)
//              AND (:city IS NULL OR LOWER(mo.city) = LOWER(CAST(:city AS text)))
//              AND (:country IS NULL OR LOWER(mo.country) = LOWER(CAST(:country AS text)))
//            ORDER BY sf.rating_average DESC NULLS LAST
//            """,
//            countQuery = """
//            SELECT COUNT(*)
//            FROM sports_facility sf
//            JOIN users u ON u.id = sf.user_id
//            LEFT JOIN map_object mo ON mo.id = sf.map_object_id
//            WHERE (LOWER(sf.name) LIKE LOWER(CONCAT('%', CAST(:search AS text), '%'))
//                   OR LOWER(COALESCE(sf.description, '')) LIKE LOWER(CONCAT('%', CAST(:search AS text), '%'))
//                   OR LOWER(u.username) LIKE LOWER(CONCAT('%', CAST(:search AS text), '%'))
//                   OR LOWER(u.email) LIKE LOWER(CONCAT('%', CAST(:search AS text), '%')))
//              AND (:minRating IS NULL OR sf.rating_average >= :minRating)
//              AND (:city IS NULL OR LOWER(mo.city) = LOWER(CAST(:city AS text)))
//              AND (:country IS NULL OR LOWER(mo.country) = LOWER(CAST(:country AS text)))
//            """,
//            nativeQuery = true
//    )
//    Page<SportsFacility> searchAdvanced(
//            @Param("search") String search,
//            @Param("minRating") Float minRating,
//            @Param("city") String city,
//            @Param("country") String country,
//            Pageable pageable
//    );

    @Query("""
        SELECT f
        FROM SportsFacility f
        WHERE f.object IS NOT NULL
          AND (
            6371 * acos(
                cos(radians(:lat)) *
                cos(radians(f.object.latitude)) *
                cos(radians(f.object.longitude) - radians(:lng)) +
                sin(radians(:lat)) *
                sin(radians(f.object.latitude))
            )
        ) <= :radius
        ORDER BY f.ratingAverage DESC
    """)
    Page<SportsFacility> findNearby(
            @Param("lat") BigDecimal lat,
            @Param("lng") BigDecimal lng,
            @Param("radius") double radiusKm,
            Pageable pageable
    );
}
