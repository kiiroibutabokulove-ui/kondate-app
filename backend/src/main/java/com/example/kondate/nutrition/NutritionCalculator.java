package com.example.kondate.nutrition;

import com.example.kondate.entity.Dish;
import com.example.kondate.entity.DishIngredient;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;
import org.springframework.stereotype.Component;

/** 料理の材料と分量から、1人分の栄養を計算する。 */
@Component
public class NutritionCalculator {

	/** 分量は4人分で書く決まり。 */
	public static final int SERVINGS = 4;

	private final FoodTable foods;
	private final Nutrition bowlOfRice;

	public NutritionCalculator(FoodTable foods) {
		this.foods = foods;
		Food rice = foods.find("ごはん");
		bowlOfRice = rice.per100g().times(rice.toGrams("1杯").orElseThrow() / 100);
	}

	/** 料理1品の1人分。 */
	public DishNutrition calculate(Dish dish) {
		Nutrition total = Nutrition.ZERO;
		boolean staple = false;
		List<String> unknown = new ArrayList<>();
		for (DishIngredient line : dish.getIngredients()) {
			String name = line.getIngredient().getName();
			Food food = foods.find(name);
			OptionalDouble grams = food == null ? OptionalDouble.empty() : food.toGrams(line.getAmount());
			if (grams.isEmpty()) {
				unknown.add(name);
				continue;
			}
			total = total.plus(food.per100g().times(grams.getAsDouble() / 100));
			staple |= food.staple();
		}
		boolean known = unknown.isEmpty() && !dish.getIngredients().isEmpty();
		return new DishNutrition(known ? total.times(1.0 / SERVINGS) : null, staple, unknown);
	}

	/** 1食分の合計。主食の入った料理が無ければ、ごはん1杯を足す。計算できない料理があれば nutrition は null。 */
	public MealNutrition calculateMeal(List<Dish> dishes) {
		List<DishNutrition> each = dishes.stream().map(this::calculate).toList();
		boolean riceAdded = each.stream().noneMatch(DishNutrition::staple);
		if (dishes.isEmpty() || each.stream().anyMatch(n -> n.nutrition() == null)) {
			return new MealNutrition(null, riceAdded);
		}
		Nutrition total = each.stream().map(DishNutrition::nutrition).reduce(Nutrition.ZERO, Nutrition::plus);
		return new MealNutrition(riceAdded ? total.plus(bowlOfRice) : total, riceAdded);
	}

	/** 1食分のバランスの悪さ（0 が最も良い）。計算できない料理は除いて考える。 */
	public double imbalance(List<Dish> dishes) {
		Nutrition total = calculateMeal(dishes.stream().filter(dish -> calculate(dish).nutrition() != null).toList())
				.nutrition();
		return total == null ? 0 : Balance.distance(total);
	}

	/**
	 * @param nutrition          1人分。計算できない時は null
	 * @param staple             主食の入った料理か
	 * @param unknownIngredients 栄養か重さが分からず、計算できなかった材料
	 */
	public record DishNutrition(Nutrition nutrition, boolean staple, List<String> unknownIngredients) {
	}

	public record MealNutrition(Nutrition nutrition, boolean riceAdded) {
	}
}
