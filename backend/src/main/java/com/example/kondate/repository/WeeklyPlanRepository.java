package com.example.kondate.repository;

import com.example.kondate.entity.Dish;
import com.example.kondate.entity.User;
import com.example.kondate.entity.WeeklyPlan;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface WeeklyPlanRepository extends JpaRepository<WeeklyPlan, Long> {

	Optional<WeeklyPlan> findByUserAndStartDate(User user, LocalDate startDate);

	/** この料理が入っている献立の欄を、すべて空にする。 */
	@Modifying(flushAutomatically = true, clearAutomatically = true)
	@Query("update PlanItem i set i.dish = null where i.dish = :dish")
	void removeDish(Dish dish);
}
