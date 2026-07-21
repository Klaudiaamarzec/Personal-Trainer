package heavy.repository;

import heavy.entity.Chat;
import heavy.entity.Message;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class SocialTrustTest {

    @Autowired
    private ChatRepository chatRepository;
    @Autowired
    private MessageRepository messageRepository;
    @Autowired
    private ReviewRepository reviewRepository;
    @Autowired
    private UserFavoriteRepository userFavoriteRepository;

    @Test
    void shouldResolveChatQueries() {
        var userChats = chatRepository.findByUser(1L, PageRequest.of(0, 10));
        assertThat(userChats.getTotalElements()).isEqualTo(2);

        assertThat(chatRepository.findByIdWithMessages(1L)).isPresent();
        assertThat(chatRepository.findByIdWithMessages(1L).orElseThrow().getMessages()).hasSize(4);

        List<Chat> byMembers = chatRepository.findByChatMembers(List.of(1L, 2L), 2);
        assertThat(byMembers).extracting(Chat::getId).contains(1L, 3L);
    }

    @Test
    void shouldResolveMessageQueries() {
        var history = messageRepository.findChatHistory(1L, PageRequest.of(0, 10));
        assertThat(history.getTotalElements()).isEqualTo(4);

        assertThat(messageRepository.findTopByChat_IdOrderByCreatedAtDesc(3L))
                .map(Message::getContent)
                .contains("Potwierdzam zapis 👍");

        assertThat(messageRepository.findUnreadMessagesForUser(1L)).hasSize(3);
        assertThat(messageRepository.findByChat_IdAndIsReadFalse(1L)).hasSize(2);
        assertThat(messageRepository.countByChat_IdAndIsReadFalse(1L)).isEqualTo(2);
        assertThat(messageRepository.countUnreadMessagesForUser(1L)).isEqualTo(3);
    }

    @Test
    void shouldResolveReviewQueries() {
        var authorReviews = reviewRepository.findByAuthor(1L, PageRequest.of(0, 10));
        assertThat(authorReviews.getTotalElements()).isEqualTo(2);

        var targetReviews = reviewRepository.findByTarget(3L, PageRequest.of(0, 10));
        assertThat(targetReviews.getTotalElements()).isEqualTo(2);

        assertThat(reviewRepository.getAverageRating(3L)).isEqualTo(4.5d);
        assertThat(reviewRepository.findByAuthor_IdAndTarget_Id(1L, 3L)).isPresent();
    }

    @Test
    void shouldResolveFavoriteQueriesAndDeleting() {
        assertThat(userFavoriteRepository.findByUser_Id(20L)).hasSize(5);
        assertThat(userFavoriteRepository.exists(20L, 7L)).isTrue();
        assertThat(userFavoriteRepository.findByUserIdAndItemId(20L, 2L)).isPresent();

        userFavoriteRepository.deleteByUserIdAndItemId(20L, 2L);
        assertThat(userFavoriteRepository.findByUserIdAndItemId(20L, 2L)).isNotPresent();

        userFavoriteRepository.deleteAllForUser(6L);
        assertThat(userFavoriteRepository.findByUser_Id(6L)).isEmpty();
    }
}
