package com.example.kondate.nutrition;

import com.example.kondate.entity.Dish;
import com.example.kondate.entity.DishIngredient;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

/**
 * 料理の材料と分量から、1人分の栄養を計算する。
 * 元の数字は resources の nutrition.csv（文部科学省「日本食品標準成分表（八訂）」を加工して作成）。
 * 利用者が書きかえる物ではないので、データベースには入れず、起動した時に1回だけ読む。
 */
@Component
public class NutritionCalculator {

	/** 分量は4人分で書く決まり。 */
	public static final int SERVINGS = 4;

	/** 成分表の番号の頭2けたが 06 なら野菜。 */
	private static final String VEGETABLE_PREFIX = "06";

	private final Map<String, Food> foods = new HashMap<>();
	private final Nutrition bowlOfRice;

	public NutritionCalculator() throws IOException {
		new ClassPathResource("nutrition.csv").getContentAsString(StandardCharsets.UTF_8).lines().skip(1)
				.map(line -> line.split(",", -1)).forEach(this::addFood);
		Food rice = foods.get("ごはん");
		bowlOfRice = rice.per100g().times(rice.toGrams("1杯").orElseThrow() / 100);
	}

	/** 1行＝「食材;別名,番号,食品名,kcal,たんぱく質,脂質,炭水化物,食塩,主食,食べられる割合,大さじ1のg,単位=g;単位=g」 */
	private void addFood(String[] cells) {
		double[] n = new double[5];
		for (int i = 0; i < n.length; i++) {
			n[i] = Double.parseDouble(cells[3 + i]);
		}
		Map<String, Double> units = new HashMap<>();
		for (String unit : cells[11].split(";")) {
			if (!unit.isEmpty()) {
				String[] nameAndGrams = unit.split("=");
				units.put(nameAndGrams[0], Double.valueOf(nameAndGrams[1]));
			}
		}
		double vegetable = cells[1].startsWith(VEGETABLE_PREFIX) ? 100 : 0;
		Food food = new Food(new Nutrition(n[0], n[1], n[2], n[3], n[4], vegetable), cells[8].equals("○"),
				Double.parseDouble(cells[9]), cells[10].isEmpty() ? null : Double.valueOf(cells[10]), units);
		for (String name : cells[0].split(";")) {
			foods.put(name, food);
		}
	}

	/** 料理1品の1人分。 */
	public DishNutrition calculate(Dish dish) {
		Nutrition total = Nutrition.ZERO;
		boolean staple = false;
		List<String> unknown = new ArrayList<>();
		for (DishIngredient line : dish.getIngredients()) {
			String name = line.getIngredient().getName();
			Food food = foods.get(name);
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
