package heavy.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name="map_object")
public class MapObject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotNull
    @Column(name="latitude", nullable = false, precision = 10, scale = 8)
    private BigDecimal latitude;

    @NotNull
    @Column(name="longitude", nullable = false, precision = 11, scale = 8)
    private BigDecimal longitude;

    @Column(name="address", columnDefinition = "TEXT")
    private String address;

    @Column(name="city", length = 100)
    private String city;

    @Column(name="country", length = 100)
    private String country;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "type_id")
    private MapType mapType;

    @OneToMany(mappedBy = "object")
    private List<SportsFacility> sportsFacilities = new ArrayList<>();

    @OneToMany(mappedBy = "mapObject")
    private List<SportEvent> sportEvents = new ArrayList<>();
}
