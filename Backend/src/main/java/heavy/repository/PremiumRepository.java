package heavy.repository;

import heavy.entity.Premium;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PremiumRepository extends JpaRepository<Premium, Long> {
}
