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
@Table(name="sports_facility")
public class SportsFacility {

    @Id
    private Long userId;
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name="name")
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "website", columnDefinition = "TEXT")
    private String website;

    @Column(name = "rating_average")
    private Float ratingAverage;

    @Column(name = "rating_count")
    private Integer ratingCount = 0;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "map_object_id")
    private MapObject object;

    @OneToMany(mappedBy = "sportFacility", cascade = CascadeType.ALL)
    private List<MembershipPlan> membershipPlans = new ArrayList<>();
}
