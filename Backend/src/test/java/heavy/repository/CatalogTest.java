package heavy.repository;

import heavy.entity.Item;
import heavy.entity.Premium;
import heavy.enums.ItemType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class  CatalogTest {

    @Autowired
    private ItemRepository itemRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private PremiumRepository premiumRepository;
    @Autowired
    private ProductTypeRepository productTypeRepository;
    @Autowired
    private MembershipPlanRepository membershipPlanRepository;

    @Test
    void shouldFindItemsByTypeWithPagination() {
        var page = itemRepository.findByType(ItemType.PRODUCT, PageRequest.of(0, 10));
        assertThat(page.getTotalElements()).isEqualTo(4);
        assertThat(page.getContent()).extracting(Item::getType).containsOnly(ItemType.PRODUCT);
    }

    @Test
    void shouldResolveProductRepositoryQueries() {
        assertThat(productRepository.findByTrainer_UserId(3L)).hasSize(1);
        assertThat(productRepository.findByProductType_Id(1)).hasSize(1);
        assertThat(productRepository.findActiveProductsByTrainer(4L)).hasSize(1);

        var byTrainer = productRepository.searchProductsByTrainer(3L, "Strength", PageRequest.of(0, 10));
        assertThat(byTrainer.getTotalElements()).isEqualTo(1);

        var advanced = productRepository.searchAdvanced(
                "plan",
                null,
                null,
                new BigDecimal("100.00"),
                new BigDecimal("250.00"),
                80,
                90,
                true,
                "MALE",
                PageRequest.of(0, 10)
        );
        assertThat(advanced.getTotalElements()).isEqualTo(1);
        assertThat(advanced.getContent().getFirst().getItemId()).isEqualTo(1L);
    }

    @Test
    void shouldResolvePremiumAdvancedSearch() {
        var page = premiumRepository.searchAdvanced(
                "Trainer",
                BigDecimal.ZERO,
                new BigDecimal("100.00"),
                1,
                40,
                PageRequest.of(0, 10)
        );

        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(page.getContent())
                .extracting(Premium::getItemId)
                .containsExactly(8L);
    }

    @Test
    void shouldResolveMembershipPlanSortingQueries() {
        assertThat(membershipPlanRepository.findBySportFacility_UserId(5L)).hasSize(2);

        var byPriceAsc = membershipPlanRepository.findBySportFacility_UserIdOrderByPriceAsc(10L);
        assertThat(byPriceAsc).hasSize(2);
        assertThat(byPriceAsc.getFirst().getPrice()).isEqualByComparingTo("89.00");

        var byDurationAsc = membershipPlanRepository.findBySportFacility_UserIdOrderByDurationDaysAsc(10L);
        assertThat(byDurationAsc).hasSize(2);
        assertThat(byDurationAsc.getFirst().getDurationDays()).isEqualTo(30);

        var byPriceDesc = membershipPlanRepository.findBySportFacility_UserIdOrderByPriceDesc(10L);
        assertThat(byPriceDesc.getFirst().getPrice()).isEqualByComparingTo("999.00");
    }

    @Test
    void shouldFindProductTypeByName() {
        var anyProductType = productTypeRepository.findAll().stream().findFirst();
        assertThat(anyProductType).isPresent();
        assertThat(productTypeRepository.findByName(anyProductType.orElseThrow().getName())).isPresent();
    }
}
