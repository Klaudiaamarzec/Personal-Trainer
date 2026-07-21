package heavy.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class LocationTest {

    @Autowired
    private MapObjectRepository mapObjectRepository;
    @Autowired
    private MapTypeRepository mapTypeRepository;

    @Test
    void shouldResolveMapObjectQueries() {
        assertThat(mapObjectRepository.findByCity("Szczecin")).hasSize(2);
        assertThat(mapObjectRepository.findByCountryAndCity("Poland", "Szczecin")).hasSize(2);
        assertThat(mapObjectRepository.findByMapType_Id(1)).hasSizeGreaterThanOrEqualTo(1);
        assertThat(mapObjectRepository.findBySportsFacilities_UserId(5L)).hasSize(1);
        assertThat(mapObjectRepository.findBySportEvents_ItemId(5L)).hasSize(1);

        var withinRadius = mapObjectRepository.findWithinRadius(
                new BigDecimal("53.428543"),
                new BigDecimal("14.552812"),
                5.0
        );
        assertThat(withinRadius).isNotEmpty();
    }

    @Test
    void shouldFindMapTypeByName() {
        var anyMapType = mapTypeRepository.findAll().stream().findFirst();
        assertThat(anyMapType).isPresent();
        assertThat(mapTypeRepository.findByName(anyMapType.orElseThrow().getName())).isPresent();
    }
}
