package com.example.kondate.service;

import com.example.kondate.dto.PlanResponse;
import com.example.kondate.entity.Category;
import com.example.kondate.entity.Dish;
import com.example.kondate.entity.PlanItem;
import com.example.kondate.entity.User;
import com.example.kondate.entity.WeeklyPlan;
import com.example.kondate.nutrition.NutritionCalculator;
import com.example.kondate.repository.CategoryRepository;
import com.example.kondate.repository.DishRepository;
import com.example.kondate.repository.WeeklyPlanRepository;
import com.example.kondate.service.MenuPlanner.Conditions;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlanService {

	private final WeeklyPlanRepository plans;
	private final DishRepository dishes;
	private final CategoryRepository categories;
	private final NutritionCalculator nutritionCalculator;
	private final Clock clock;
	private final Random random = new Random();

	public PlanService(WeeklyPlanRepository plans, DishRepository dishes, CategoryRepository categories,
			NutritionCalculator nutritionCalculator, Clock clock) {
		this.plans = plans;
		this.dishes = dishes;
		this.categories = categories;
		this.nutritionCalculator = nutritionCalculator;
		this.clock = clock;
	}

	@Transactional(readOnly = true)
	public PlanResponse find(User user, String week) {
		LocalDate startDate = startDateOf(week);
		return plans.findByUserAndStartDate(user, startDate)
				.map(plan -> PlanResponse.from(plan, user, today(), List.of(), nutritionCalculator))
				.orElseGet(() -> PlanResponse.empty(startDate));
	}

	/** おまかせで作る。今週なら、過ぎた日はそのまま残し、今日から日曜までを作る。 */
	@Transactional
	public PlanResponse generate(User user, String week, List<String> ingredients) {
		LocalDate startDate = startDateOf(week);
		List<Category> columns = categories.findAllByOrderById();
		WeeklyPlan plan = plans.findByUserAndStartDate(user, startDate)
				.orElseGet(() -> plans.save(new WeeklyPlan(user, startDate, columns)));

		int firstDay = (int) Math.max(0, ChronoUnit.DAYS.between(startDate, today()));
		Dish[][] table = new Dish[MenuPlanner.DAYS][columns.size()];
		for (PlanItem item : plan.getItems()) {
			if (item.getDayIndex() < firstDay) {
				table[item.getDayIndex()][columns.indexOf(item.getCategory())] = item.getDish();
			}
		}
		List<Dish> candidates = dishes.search(user, null, null, null, null, null, null);
		List<String> unused = new MenuPlanner(candidates, columns, Conditions.of(user),
				nutritionCalculator::imbalance, table, random)
				.fill(firstDay, clean(ingredients));
		for (PlanItem item : plan.getItems()) {
			item.setDish(table[item.getDayIndex()][columns.indexOf(item.getCategory())]);
		}
		return PlanResponse.from(plan, user, today(), unused, nutritionCalculator);
	}

	private LocalDate today() {
		return LocalDate.now(clock);
	}

	private LocalDate startDateOf(String week) {
		LocalDate monday = today().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
		return switch (week) {
			case "this" -> monday;
			case "next" -> monday.plusWeeks(1);
			default -> throw new BadInputException("週は今週か来週を選んでください");
		};
	}

	/** 前後の空白を取り、空の行と重なりを除く。 */
	private static List<String> clean(List<String> ingredients) {
		if (ingredients == null) {
			return List.of();
		}
		return ingredients.stream().filter(Objects::nonNull).map(String::strip).filter(name -> !name.isEmpty())
				.distinct().toList();
	}
}
