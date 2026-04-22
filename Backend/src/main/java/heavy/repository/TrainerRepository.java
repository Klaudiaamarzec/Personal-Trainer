package heavy.repository;

import heavy.entity.Trainer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TrainerRepository extends JpaRepository<Trainer, Long> {

    Optional<Trainer> findByUser_Id(Long userId);

    boolean existsByUser_Id(Long userId);
}
