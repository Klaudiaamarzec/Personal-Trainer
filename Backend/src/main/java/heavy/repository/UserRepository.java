package heavy.repository;

import heavy.entity.User;
import heavy.enums.UserRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUserName(String username);

    Optional<User> findByEmail(String email);

    @Query(value = """
    SELECT *
    FROM users u
    WHERE u.role = CAST(:#{#role.name()} AS user_role)
""", nativeQuery = true)
    List<User> findByRole(@Param("role") UserRole role);

    @Query(
            value = """
            SELECT DISTINCT u.*
            FROM users u
            LEFT JOIN trainer t ON t.user_id = u.id
            LEFT JOIN customer c ON c.user_id = u.id
            LEFT JOIN sports_facility sf ON sf.user_id = u.id
            WHERE (COALESCE(CAST(:search AS text), '') = ''
                   OR LOWER(u.username) LIKE LOWER(CONCAT('%', CAST(:search AS text), '%'))
                   OR LOWER(u.email) LIKE LOWER(CONCAT('%', CAST(:search AS text), '%'))
                   OR LOWER(COALESCE(c.first_name, '')) LIKE LOWER(CONCAT('%', CAST(:search AS text), '%'))
                   OR LOWER(COALESCE(c.last_name, '')) LIKE LOWER(CONCAT('%', CAST(:search AS text), '%'))
                   OR LOWER(COALESCE(t.first_name, '')) LIKE LOWER(CONCAT('%', CAST(:search AS text), '%'))
                   OR LOWER(COALESCE(t.last_name, '')) LIKE LOWER(CONCAT('%', CAST(:search AS text), '%'))
                   OR LOWER(COALESCE(t.bio, '')) LIKE LOWER(CONCAT('%', CAST(:search AS text), '%'))
                   OR LOWER(COALESCE(sf.name, '')) LIKE LOWER(CONCAT('%', CAST(:search AS text), '%'))
                   OR LOWER(COALESCE(sf.description, '')) LIKE LOWER(CONCAT('%', CAST(:search AS text), '%')))
              AND u.role = COALESCE(CAST(:role AS user_role), u.role)
              AND (COALESCE(CAST(:country AS text), '') = ''
                   OR (t.user_id IS NOT NULL AND LOWER(COALESCE(t.country, '')) = LOWER(CAST(:country AS text))))
              AND (COALESCE(CAST(:city AS text), '') = ''
                   OR (t.user_id IS NOT NULL AND LOWER(COALESCE(t.city, '')) = LOWER(CAST(:city AS text))))
              AND (:hasCertificate IS NULL
                   OR (t.user_id IS NOT NULL AND t.has_certificate = :hasCertificate))
              AND (:minExperience IS NULL
                   OR (t.user_id IS NOT NULL AND t.experience >= :minExperience))
              AND (:maxExperience IS NULL
                   OR (t.user_id IS NOT NULL AND t.experience <= :maxExperience))
              AND (:minRating IS NULL
                   OR ((t.user_id IS NOT NULL AND t.rating_average >= :minRating)
                       OR (sf.user_id IS NOT NULL AND sf.rating_average >= :minRating)))
              AND (COALESCE(CAST(:facilityName AS text), '') = ''
                   OR (sf.user_id IS NOT NULL AND LOWER(COALESCE(sf.name, '')) LIKE LOWER(CONCAT('%', CAST(:facilityName AS text), '%'))))
            ORDER BY u.created_at DESC
            """,
            countQuery = """
            SELECT COUNT(DISTINCT u.id)
            FROM users u
            LEFT JOIN trainer t ON t.user_id = u.id
            LEFT JOIN customer c ON c.user_id = u.id
            LEFT JOIN sports_facility sf ON sf.user_id = u.id
            WHERE (COALESCE(CAST(:search AS text), '') = ''
                   OR LOWER(u.username) LIKE LOWER(CONCAT('%', CAST(:search AS text), '%'))
                   OR LOWER(u.email) LIKE LOWER(CONCAT('%', CAST(:search AS text), '%'))
                   OR LOWER(COALESCE(c.first_name, '')) LIKE LOWER(CONCAT('%', CAST(:search AS text), '%'))
                   OR LOWER(COALESCE(c.last_name, '')) LIKE LOWER(CONCAT('%', CAST(:search AS text), '%'))
                   OR LOWER(COALESCE(t.first_name, '')) LIKE LOWER(CONCAT('%', CAST(:search AS text), '%'))
                   OR LOWER(COALESCE(t.last_name, '')) LIKE LOWER(CONCAT('%', CAST(:search AS text), '%'))
                   OR LOWER(COALESCE(t.bio, '')) LIKE LOWER(CONCAT('%', CAST(:search AS text), '%'))
                   OR LOWER(COALESCE(sf.name, '')) LIKE LOWER(CONCAT('%', CAST(:search AS text), '%'))
                   OR LOWER(COALESCE(sf.description, '')) LIKE LOWER(CONCAT('%', CAST(:search AS text), '%')))
              AND u.role = COALESCE(CAST(:role AS user_role), u.role)
              AND (COALESCE(CAST(:country AS text), '') = ''
                   OR (t.user_id IS NOT NULL AND LOWER(COALESCE(t.country, '')) = LOWER(CAST(:country AS text))))
              AND (COALESCE(CAST(:city AS text), '') = ''
                   OR (t.user_id IS NOT NULL AND LOWER(COALESCE(t.city, '')) = LOWER(CAST(:city AS text))))
              AND (:hasCertificate IS NULL
                   OR (t.user_id IS NOT NULL AND t.has_certificate = :hasCertificate))
              AND (:minExperience IS NULL
                   OR (t.user_id IS NOT NULL AND t.experience >= :minExperience))
              AND (:maxExperience IS NULL
                   OR (t.user_id IS NOT NULL AND t.experience <= :maxExperience))
              AND (:minRating IS NULL
                   OR ((t.user_id IS NOT NULL AND t.rating_average >= :minRating)
                       OR (sf.user_id IS NOT NULL AND sf.rating_average >= :minRating)))
              AND (COALESCE(CAST(:facilityName AS text), '') = ''
                   OR (sf.user_id IS NOT NULL AND LOWER(COALESCE(sf.name, '')) LIKE LOWER(CONCAT('%', CAST(:facilityName AS text), '%'))))
            """,
            nativeQuery = true
    )
    Page<User> searchAdvanced(
            @Param("search") String search,
            @Param("role") String role,
            @Param("country") String country,
            @Param("city") String city,
            @Param("hasCertificate") Boolean hasCertificate,
            @Param("minExperience") Integer minExperience,
            @Param("maxExperience") Integer maxExperience,
            @Param("minRating") Float minRating,
            @Param("facilityName") String facilityName,
            Pageable pageable
    );
}
