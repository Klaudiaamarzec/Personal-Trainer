package heavy.repository;

import heavy.entity.Trainer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TrainerRepository extends JpaRepository<Trainer, Long> {

    Optional<Trainer> findByUser_Id(Long userId);

    boolean existsByUser_Id(Long userId);

    @Query("SELECT t FROM Trainer t ORDER BY t.ratingAverage DESC")
    Page<Trainer> findTopRatedTrainers(Pageable pageable);

    @Query("SELECT t FROM Trainer t WHERE t.hasCertificate = true ORDER BY t.ratingAverage DESC")
    List<Trainer> findCertifiedTrainers();

//    @Query("""
//        SELECT t
//        FROM Trainer t
//        WHERE (LOWER(t.firstName) LIKE LOWER(CONCAT('%', :search, '%'))
//               OR LOWER(t.lastName) LIKE LOWER(CONCAT('%', :search, '%'))
//               OR LOWER(t.bio) LIKE LOWER(CONCAT('%', :search, '%'))
//               OR LOWER(t.user.userName) LIKE LOWER(CONCAT('%', :search, '%'))
//               OR LOWER(t.user.email) LIKE LOWER(CONCAT('%', :search, '%')))
//          AND (:country IS NULL OR LOWER(t.country) = LOWER(:country))
//          AND (:city IS NULL OR LOWER(t.city) = LOWER(:city))
//          AND (:hasCertificate IS NULL OR t.hasCertificate = :hasCertificate)
//          AND (:minExperience IS NULL OR t.experience >= :minExperience)
//          AND (:maxExperience IS NULL OR t.experience <= :maxExperience)
//          AND (:minRating IS NULL OR t.ratingAverage >= :minRating)
//        ORDER BY t.ratingAverage DESC
//    """)
//    Page<Trainer> searchAdvanced(
//            @Param("search") String search,
//            @Param("country") String country,
//            @Param("city") String city,
//            @Param("hasCertificate") Boolean hasCertificate,
//            @Param("minExperience") Integer minExperience,
//            @Param("maxExperience") Integer maxExperience,
//            @Param("minRating") Float minRating,
//            Pageable pageable
//    );
}
