package heavy.repository;

import heavy.entity.UserFavorite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserFavoriteRepository extends JpaRepository<UserFavorite, Long> {

    List<UserFavorite> findByUser_Id(Long userId);

    @Query("SELECT COUNT(f) > 0 FROM UserFavorite f WHERE f.user.id = :userId AND f.item.id = :itemId")
    boolean exists(@Param("userId") Long userId, @Param("itemId") Long itemId);

    @Modifying
    @Query("DELETE FROM UserFavorite f WHERE f.user.id = :userId AND f.item.id = :itemId")
    void deleteByUserIdAndItemId(@Param("userId") Long userId, @Param("itemId") Long itemId);

    @Modifying
    @Query("DELETE FROM UserFavorite f WHERE f.user.id = :userId")
    void deleteAllForUser(@Param("userId") Long userId);

    @Query("SELECT f FROM UserFavorite f WHERE f.user.id = :userId AND f.item.id = :itemId")
    Optional<UserFavorite> findByUserIdAndItemId(@Param("userId") Long userId, @Param("itemId") Long itemId);
}
