package com.example.kondate.service;

import com.example.kondate.dto.ShoppingList;
import com.example.kondate.entity.DishIngredient;
import com.example.kondate.entity.Ingredient;
import com.example.kondate.entity.PlanItem;
import com.example.kondate.entity.User;
import com.example.kondate.entity.WeeklyPlan;
import com.example.kondate.nutrition.Food;
import com.example.kondate.nutrition.FoodTable;
import com.example.kondate.repository.WeeklyPlanRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 献立の材料を、売り場ごとの買い物リストにまとめる。 */
@Service
public class ShoppingService {

	private static final String OTHER = "その他";

	/** 店の入口から回る順。 */
	static final List<String> SHOPS = List.of("野菜・きのこ・果物", "豆腐・練り物・漬物", "魚", "肉・ハム", "卵・乳製品",
			"米・パン・麺", "缶詰・乾物", "冷凍食品", "調味料・油・粉", OTHER);

	private final WeeklyPlanRepository plans;
	private final FoodTable foods;
	private final WeekCalendar calendar;

	public ShoppingService(WeeklyPlanRepository plans, FoodTable foods, WeekCalendar calendar) {
		this.plans = plans;
		this.foods = foods;
		this.calendar = calendar;
	}

	/** 材料1つを、どの欄の料理でどれだけ使うか。 */
	private record Use(PlanItem item, String amount) {
	}

	@Transactional(readOnly = true)
	public ShoppingList find(User user, String week) {
		Optional<WeeklyPlan> plan = plans.findByUserAndStartDate(user, calendar.startDateOf(week));
		Map<String, List<ShoppingList.Item>> byShop = new LinkedHashMap<>();
		SHOPS.forEach(shop -> byShop.put(shop, new ArrayList<>()));
		plan.ifPresent(found -> collect(found).forEach((ingredient, uses) ->
				byShop.get(shopOf(ingredient)).add(toItem(ingredient, uses, new Portion(user.getFamilySize())))));
		return new ShoppingList(plan.isPresent(), byShop.entrySet().stream()
				.filter(entry -> !entry.getValue().isEmpty())
				.map(entry -> new ShoppingList.Section(entry.getKey(), entry.getValue())).toList());
	}

	/** 「買った」の印を付ける・外す。 */
	@Transactional
	public void check(User user, String week, Long ingredientId, boolean bought) {
		Map<Ingredient, List<Use>> list = plans.findByUserAndStartDate(user, calendar.startDateOf(week))
				.map(this::collect).orElse(Map.of());
		Ingredient ingredient = list.keySet().stream().filter(key -> key.getId().equals(ingredientId)).findFirst()
				.orElseThrow(() -> new NotFoundException("買い物リストに無い材料です"));
		for (Use use : list.get(ingredient)) {
			if (bought) {
				use.item().getBought().add(ingredient);
			} else {
				use.item().getBought().remove(ingredient);
			}
		}
	}

	/** 今日からあとの料理の材料を、材料ごとに集める。 */
	private Map<Ingredient, List<Use>> collect(WeeklyPlan plan) {
		LocalDate today = calendar.today();
		Map<Ingredient, List<Use>> uses = new LinkedHashMap<>();
		for (PlanItem item : plan.getItems()) {
			if (item.getDish() == null || plan.getStartDate().plusDays(item.getDayIndex()).isBefore(today)) {
				continue;
			}
			for (DishIngredient line : item.getDish().getIngredients()) {
				if (!shopOf(line.getIngredient()).isEmpty()) {
					uses.computeIfAbsent(line.getIngredient(), key -> new ArrayList<>())
							.add(new Use(item, line.getAmount()));
				}
			}
		}
		return uses;
	}

	private ShoppingList.Item toItem(Ingredient ingredient, List<Use> uses, Portion portion) {
		List<Use> left = uses.stream().filter(use -> !use.item().getBought().contains(ingredient)).toList();
		Food food = foods.find(ingredient.getName());
		AmountTotal total = new AmountTotal(food == null ? Map.of() : food.unitGrams(), portion.scale());
		(left.isEmpty() ? uses : left).forEach(use -> total.add(use.amount()));
		return new ShoppingList.Item(ingredient.getId(), ingredient.getName(), total.toString(),
				uses.stream().map(use -> use.item().getDish().getName()).distinct().toList(),
				left.isEmpty(), !left.isEmpty() && left.size() < uses.size());
	}

	/** 売り場。表に無い材料は「その他」、買わない物（水）は空。 */
	private String shopOf(Ingredient ingredient) {
		Food food = foods.find(ingredient.getName());
		return food == null ? OTHER : food.shop();
	}
}
