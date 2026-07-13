package heavy.repository;

import heavy.entity.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MessageRepository extends JpaRepository<Message, Long> {

    @Query("SELECT m FROM Message m WHERE m.chat.id = :chatId ORDER BY m.createdAt ASC")
    Page<Message> findChatHistory(@Param("chatId") Long chatId, Pageable pageable);

    Optional<Message> findTopByChat_IdOrderByCreatedAtDesc(@Param("chatId") Long chatId);

    @Query("""
        SELECT m
        FROM Message m
        JOIN m.chat c
        JOIN c.members u
        WHERE u.id = :userId
          AND m.sender.id <> :userId
          AND m.isRead = false
    """)
    List<Message> findUnreadMessagesForUser(@Param("userId") Long userId);

    List<Message> findByChat_IdAndIsReadFalse(Long chatId);

    long countByChat_IdAndIsReadFalse(Long chatId);

    @Query("""
        SELECT COUNT(m)
        FROM Message m
        JOIN m.chat c
        JOIN c.members u
        WHERE u.id = :userId
          AND m.sender.id <> :userId
          AND m.isRead = false
    """)
    long countUnreadMessagesForUser(@Param("userId") Long userId);
}
