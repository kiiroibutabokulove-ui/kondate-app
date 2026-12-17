package com.example.kondate.dto;

import com.example.kondate.entity.Dish;
import com.example.kondate.nutrition.Balance;
import com.example.kondate.nutrition.Nutrition;
import com.example.kondate.nutrition.NutritionCalculator;
import com.example.kondate.nutrition.NutritionCalculator.MealNutrition;
import java.util.List;

/**
 * 1日分の献立の栄養（1人分）。
 *
 * @param riceAdded     主食が無いので、ごはん1杯を足したか
 * @param unknownDishes 計算できない料理の名前。1つでもあれば nutrition と balance は null
 */
public record MealDetail(Nutrition nutrition, Balance balance, boolean riceAdded, List<String> unknownDishes) {

	public static MealDetail of(List<Dish> dishes, NutritionCalculator calculator) {
		MealNutrition meal = calculator.calculateMeal(dishes);
		List<String> unknownDishes = dishes.stream().filter(dish -> calculator.calculate(dish).nutrition() == null)
				.map(Dish::getName).toList();
		return new MealDetail(meal.nutrition(), meal.nutrition() == null ? null : Balance.of(meal.nutrition()),
				meal.riceAdded(), unknownDishes);
	}
}
