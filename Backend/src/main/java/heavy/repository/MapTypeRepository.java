package heavy.repository;

import heavy.entity.MapType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MapTypeRepository extends JpaRepository<MapType, Integer> {
    Optional<MapType> findByName(String name);
}
