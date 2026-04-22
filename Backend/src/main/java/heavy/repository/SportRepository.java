package heavy.repository;

import heavy.entity.Sport;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Set;

import java.util.Optional;

public interface SportRepository extends JpaRepository<Sport, Integer> {

    Optional<Sport> findByName(String name);

    Set<Sport> findByUsers_Id(Long userId);

    Set<Sport> findByEvents_ItemId(Long eventId);
}
