package heavy.repository;

import heavy.entity.SportsFacility;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SportsFacilityRepository extends JpaRepository<SportsFacility, Long> {

    Optional<SportsFacility> findByUser_Id(Long userId);

    boolean existsByUser_Id(Long userId);
}
