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

    @Query("""
        SELECT f
        FROM SportsFacility f
        WHERE (LOWER(f.name) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(f.description) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(f.user.userName) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(f.user.email) LIKE LOWER(CONCAT('%', :search, '%')))
          AND (:minRating IS NULL OR f.ratingAverage >= :minRating)
          AND (:city IS NULL OR LOWER(f.object.city) = LOWER(:city))
          AND (:country IS NULL OR LOWER(f.object.country) = LOWER(:country))
        ORDER BY f.ratingAverage DESC
    """)
    Page<SportsFacility> searchAdvanced(
            @Param("search") String search,
            @Param("minRating") Float minRating,
            @Param("city") String city,
            @Param("country") String country,
            Pageable pageable
    );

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
