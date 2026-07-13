package heavy.repository;

import heavy.entity.Sport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface SportRepository extends JpaRepository<Sport, Integer> {

    Set<Sport> findByUsers_Id(Long userId);

    Set<Sport> findByEvents_ItemId(Long eventId);

    @Query("SELECT s FROM Sport s WHERE LOWER(s.name) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<Sport> searchByName(@Param("search") String search);
}
