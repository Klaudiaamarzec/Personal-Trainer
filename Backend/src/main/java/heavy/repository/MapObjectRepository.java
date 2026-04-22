package heavy.repository;

import heavy.entity.MapObject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface MapObjectRepository extends JpaRepository<MapObject, Long> {

    List<MapObject> findByCity(String city);

    List<MapObject> findByCountryAndCity(String country, String city);

    List<MapObject> findByMapType_Id(Integer typeId);

    List<MapObject> findBySportsFacilities_UserId(Long facilityId);

    List<MapObject> findBySportEvents_ItemId(Long eventId);

    @Query(value = """
    SELECT m.*
    FROM map_object m
    WHERE (
        6371 * acos(
            cos(radians(:lat)) *
            cos(radians(m.latitude)) *
            cos(radians(m.longitude) - radians(:lng)) +
            sin(radians(:lat)) *
            sin(radians(m.latitude))
        )
    ) <= :radius
""", nativeQuery = true)
    List<MapObject> findWithinRadius(
            @Param("lat") BigDecimal latitude,
            @Param("lng") BigDecimal longitude,
            @Param("radius") double radiusKm
    );
}
