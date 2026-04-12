package heavy.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name="trainer")
public class Trainer {

    @Id
    private Long userId;
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "first_name", length = 100)
    private String firstName;

    @Column(name = "last_name", length = 100)
    private String lastName;

    @Column(name = "city", length = 100)
    private String city;

    @Column(name = "country", length = 100)
    private String country;

    @Column(name = "bio", columnDefinition = "TEXT")
    private String bio;

    @Column(name = "experience")
    private Integer experience;

    @Column(name = "has_certificate")
    private Boolean hasCertificate = false;

    @Column(name = "rating_average")
    private Float ratingAverage;

    @Column(name = "rating_count")
    private Integer ratingCount = 0;

    @Column(name = "payment_account_id")
    private String paymentAccountId;

    @OneToMany(mappedBy = "trainer")
    private List<Product> products = new ArrayList<>();

    @OneToMany(mappedBy = "trainer", cascade = CascadeType.ALL)
    private List<TrainerPremium> premiums = new ArrayList<>();

    @OneToMany(mappedBy = "trainer", cascade = CascadeType.ALL)
    private List<TrainerSubscription> subscriptions = new ArrayList<>();
}
