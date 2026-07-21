package heavy.repository;

import heavy.entity.User;
import heavy.enums.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUserName(String username);

    Optional<User> findByEmail(String email);

    @Query(value = """
    SELECT *
    FROM users u
    WHERE u.role = CAST(:#{#role.name()} AS user_role)
""", nativeQuery = true)
    List<User> findByRole(@Param("role") UserRole role);
}
