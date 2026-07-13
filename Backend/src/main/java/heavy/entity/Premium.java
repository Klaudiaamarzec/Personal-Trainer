package heavy.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name="premium")
public class Premium {

    @Id
    private Long itemId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "item_id")
    private Item item;

    @NotNull
    @Column(name="duration_days", nullable = false)
    private Integer durationDays;

    @OneToMany(mappedBy = "premium")
    private List<TrainerPremium> trainerPremiums = new ArrayList<>();
}
