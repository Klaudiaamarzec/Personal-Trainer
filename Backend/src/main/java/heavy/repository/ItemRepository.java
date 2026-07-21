package heavy.repository;

import heavy.entity.Item;
import heavy.enums.ItemType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ItemRepository extends JpaRepository<Item, Long> {

    @Query(
            value = """
            SELECT *
            FROM item i
            WHERE i.type = CAST(:#{#type.name()} AS item_type)
            """,
            countQuery = """
            SELECT COUNT(*)
            FROM item i
            WHERE i.type = CAST(:#{#type.name()} AS item_type)
            """,
            nativeQuery = true
    )
    Page<Item> findByType(@Param("type") ItemType type, Pageable pageable);
}