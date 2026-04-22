package heavy.repository;

import heavy.entity.Chat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface ChatRepository extends JpaRepository<Chat, Long> {

    @Query("SELECT c FROM Chat c JOIN c.members m WHERE m.id = :userId ORDER BY c.createdAt ASC ")
    List<Chat> findByUser(@Param("userId") Long userId);

    @Query("SELECT c FROM Chat c LEFT JOIN FETCH c.messages WHERE c.id = :id")
    Optional<Chat> findByIdWithMessages(Long id);

    @Query("""
        SELECT c
        FROM Chat c
        JOIN c.members m
        WHERE m.id IN :userIds
        GROUP BY c.id
        HAVING COUNT(DISTINCT m.id) = :size
        """)
    List<Chat> findByChatMembers(@Param("userIds") List<Long> userIds,
                                     @Param("size") long size);
}
