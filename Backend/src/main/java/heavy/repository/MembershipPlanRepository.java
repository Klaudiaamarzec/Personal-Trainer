package heavy.repository;

import heavy.entity.MembershipPlan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MembershipPlanRepository extends JpaRepository<MembershipPlan, Long> {

    List<MembershipPlan> findBySportFacility_UserId(Long userId);

    List<MembershipPlan> findBySportFacility_UserIdOrderByPriceAsc(Long userId);

    List<MembershipPlan> findBySportFacility_UserIdOrderByDurationDaysAsc(Long userId);

    List<MembershipPlan> findBySportFacility_UserIdOrderByPriceDesc(Long userId);
}
