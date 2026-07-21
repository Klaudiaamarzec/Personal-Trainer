package heavy.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import heavy.enums.UserRole;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.PostgreSQLEnumJdbcType;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(
        name = "users",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_users_username", columnNames = "username"),
                @UniqueConstraint(name = "uk_users_email", columnNames = "email")
        }
)
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name="username", length = 64, nullable = false)
    private String userName;

    @NotBlank
    @Column(name="password", columnDefinition = "TEXT", nullable = false)
    private String password;

    @NotBlank
    @Column(name="email", length = 100, nullable = false)
    private String email;

    @Column(name = "phone_number", length = 30)
    private String phoneNumber;

    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(columnDefinition = "user_role", nullable = false)
    private UserRole role;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }

    @ManyToMany
    @JoinTable(
            name = "user_sport",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "sport_id")
    )
    private Set<Sport> sports = new HashSet<>();

    @ManyToMany(mappedBy = "members")
    private Set<Chat> chats = new HashSet<>();

    @OrderBy("createdAt DESC")
    @OneToMany(mappedBy = "sender")
    private List<Message> sentMessages = new ArrayList<>();

    @OneToMany(mappedBy = "user")
    private List<UserFavorite> favorites = new ArrayList<>();

    @OneToMany(mappedBy = "user")
    private List<EventParticipation> events = new ArrayList<>();

    @OneToMany(mappedBy = "organizer")
    private List<SportEvent> organizedEvents = new ArrayList<>();

    @OneToMany(mappedBy = "author")
    private List<Review> writtenReviews = new ArrayList<>();

    @OneToMany(mappedBy = "target")
    private List<Review> reviews = new ArrayList<>();
}
