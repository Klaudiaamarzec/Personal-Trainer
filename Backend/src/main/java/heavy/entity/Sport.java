package heavy.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(
        name = "sport",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "name")
        }
)
public class Sport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank
    @Column(name="name", length = 100,  nullable = false)
    private String name;

    @ManyToMany(mappedBy = "sports")
    private Set<User> users = new HashSet<>();

    @ManyToMany(mappedBy = "eventSports")
    private Set<SportEvent> events = new HashSet<>();
}
