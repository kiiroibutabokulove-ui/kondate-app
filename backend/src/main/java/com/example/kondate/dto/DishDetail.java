package com.example.kondate.dto;

import com.example.kondate.entity.Dish;
import com.example.kondate.entity.MainType;
import com.example.kondate.entity.User;
import com.example.kondate.nutrition.NutritionCalculator.DishNutrition;
import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;

/** 詳細画面に出す料理1品分。 */
public record DishDetail(Long id, String name, Long categoryId, String categoryName, List<GenreResponse> genres,
		int cookMinutes, boolean quick, boolean spicy, MainType mainType, List<IngredientDetail> ingredients,
		String steps, String tip, String taste, String memo, String recipeUrl, boolean mine,
		DishNutrition nutrition) {

	public static DishDetail from(Dish dish, User user, Map<Long, List<SubstituteDetail>> substitutes,
			DishNutrition nutrition) {
		return new DishDetail(dish.getId(), dish.getName(), dish.getCategory().getId(), dish.getCategory().getName(),
				dish.getGenres().stream().map(GenreResponse::from).toList(), dish.getCookMinutes(), dish.isQuick(),
				dish.isSpicy(), dish.getMainType(),
				dish.getIngredients().stream()
						.map(line -> new IngredientDetail(line.getIngredient().getName(), line.getAmount(),
								substitutes.getOrDefault(line.getIngredient().getId(), List.of())))
						.toList(),
				dish.getSteps(), dish.getTip(), dish.getTaste(), dish.getMemo(), dish.getRecipeUrl(),
				dish.isOwnedBy(user), nutrition);
	}

	/** 材料の分量と作り方だけを変えた写し。 */
	public DishDetail withAmounts(UnaryOperator<String> change, String newSteps) {
		return new DishDetail(id, name, categoryId, categoryName, genres, cookMinutes, quick, spicy, mainType,
				ingredients.stream()
						.map(line -> new IngredientDetail(line.name(), change.apply(line.amount()), line.substitutes()))
						.toList(),
				newSteps, tip, taste, memo, recipeUrl, mine, nutrition);
	}

	/** 材料1つ分。substitutes は、無い時の代わり。 */
	public record IngredientDetail(String name, String amount, List<SubstituteDetail> substitutes) {
	}

	public record SubstituteDetail(String name, String note) {
	}
}
