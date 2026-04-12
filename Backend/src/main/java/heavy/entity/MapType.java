package heavy.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name="map_type")
public class MapType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank
    @Column(name="name", length = 100, nullable = false)
    private String name;

    @OneToMany(mappedBy = "mapType")
    private List<MapObject> mapObjects = new ArrayList<>();
}
