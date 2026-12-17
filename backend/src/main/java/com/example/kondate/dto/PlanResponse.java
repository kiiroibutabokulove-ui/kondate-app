package com.example.kondate.dto;

import com.example.kondate.entity.Dish;
import com.example.kondate.entity.PlanItem;
import com.example.kondate.entity.User;
import com.example.kondate.entity.WeeklyPlan;
import com.example.kondate.nutrition.NutritionCalculator;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.IntStream;

/**
 * 1週間分の献立。まだ作っていない週は days が空になる。
 *
 * @param hasRepeat         同じ料理が2回以上入っているか
 * @param unusedIngredients 使いたい食材のうち、入れられなかったもの（作った直後だけ入る）
 */
public record PlanResponse(LocalDate startDate, List<Day> days, boolean hasRepeat, List<String> unusedIngredients) {

	/** meal は、入っている料理の合計。1品も無い日は null。 */
	public record Day(LocalDate date, boolean past, List<Item> items, MealDetail meal) {
	}

	public record Item(Long id, Long categoryId, String categoryName, DishSummary dish) {
	}

	public static PlanResponse empty(LocalDate startDate) {
		return new PlanResponse(startDate, List.of(), false, List.of());
	}

	public static PlanResponse from(WeeklyPlan plan, User user, LocalDate today, List<String> unusedIngredients,
			NutritionCalculator calculator) {
		List<Day> days = IntStream.range(0, 7).mapToObj(day -> {
			LocalDate date = plan.getStartDate().plusDays(day);
			List<PlanItem> planItems = plan.getItems().stream().filter(item -> item.getDayIndex() == day).toList();
			List<Dish> dishes = planItems.stream().map(PlanItem::getDish).filter(Objects::nonNull).toList();
			MealDetail meal = dishes.isEmpty() ? null : MealDetail.of(dishes, calculator);
			return new Day(date, date.isBefore(today), planItems.stream().map(item -> toItem(item, user)).toList(),
					meal);
		}).toList();

		Set<Long> seen = new HashSet<>();
		boolean hasRepeat = plan.getItems().stream().map(PlanItem::getDish).filter(Objects::nonNull)
				.anyMatch(dish -> !seen.add(dish.getId()));
		return new PlanResponse(plan.getStartDate(), days, hasRepeat, unusedIngredients);
	}

	private static Item toItem(PlanItem item, User user) {
		DishSummary dish = item.getDish() == null ? null : DishSummary.from(item.getDish(), user);
		return new Item(item.getId(), item.getCategory().getId(), item.getCategory().getName(), dish);
	}
}
