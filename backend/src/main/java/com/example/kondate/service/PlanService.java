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
import com.example.kondate.repository.PlanItemRepository;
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
	private final PlanItemRepository items;
	private final DishRepository dishes;
	private final CategoryRepository categories;
	private final NutritionCalculator nutritionCalculator;
	private final Clock clock;
	private final Random random = new Random();

	public PlanService(WeeklyPlanRepository plans, PlanItemRepository items, DishRepository dishes,
			CategoryRepository categories, NutritionCalculator nutritionCalculator, Clock clock) {
		this.plans = plans;
		this.items = items;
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

	/** 1品だけ、選んだ料理に変える。dishId が null なら、その欄を「なし」にする。 */
	@Transactional
	public PlanResponse change(User user, Long itemId, Long dishId) {
		PlanItem item = findChangeable(user, itemId);
		if (dishId == null) {
			item.setDish(null);
		} else {
			Dish dish = dishes.findById(dishId).filter(d -> d.isCommon() || d.isOwnedBy(user))
					.orElseThrow(() -> new NotFoundException("料理が見つかりません"));
			if (!dish.getCategory().equals(item.getCategory())) {
				throw new BadInputException(item.getCategory().getName() + "の料理を選んでください");
			}
			item.setDish(dish);
		}
		return PlanResponse.from(item.getPlan(), user, today(), List.of(), nutritionCalculator);
	}

	/** 1品だけ、おまかせで別の料理に変える。選び方は1週間分を作る時と同じ。 */
	@Transactional
	public PlanResponse changeAtRandom(User user, Long itemId) {
		PlanItem item = findChangeable(user, itemId);
		WeeklyPlan plan = item.getPlan();
		List<Category> columns = categories.findAllByOrderById();
		Dish[][] table = new Dish[MenuPlanner.DAYS][columns.size()];
		for (PlanItem other : plan.getItems()) {
			if (other != item) {
				table[other.getDayIndex()][columns.indexOf(other.getCategory())] = other.getDish();
			}
		}
		List<Dish> candidates = dishes.search(user, null, null, null, null, null, null).stream()
				.filter(dish -> !dish.equals(item.getDish())).toList();
		Dish dish = new MenuPlanner(candidates, columns, Conditions.of(user), nutritionCalculator::imbalance, table,
				random).choose(item.getDayIndex(), columns.indexOf(item.getCategory()));
		if (dish == null) {
			throw new BadInputException("家族の条件に合う、別の料理がありません");
		}
		item.setDish(dish);
		return PlanResponse.from(plan, user, today(), List.of(), nutritionCalculator);
	}

	/** 自分の家庭の、今日からあとの欄を探す。他の家庭の欄は、あることも教えない。 */
	private PlanItem findChangeable(User user, Long itemId) {
		PlanItem item = items.findById(itemId)
				.filter(found -> found.getPlan().getUser().getId().equals(user.getId()))
				.orElseThrow(() -> new NotFoundException("献立が見つかりません"));
		if (item.getPlan().getStartDate().plusDays(item.getDayIndex()).isBefore(today())) {
			throw new BadInputException("過ぎた日の献立は変えられません");
		}
		return item;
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
