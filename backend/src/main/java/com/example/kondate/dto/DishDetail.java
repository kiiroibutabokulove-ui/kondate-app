package com.example.kondate.dto;

import com.example.kondate.entity.Dish;
import com.example.kondate.entity.MainType;
import com.example.kondate.entity.User;
import java.util.List;

/** 詳細画面に出す料理1品分。 */
public record DishDetail(Long id, String name, Long categoryId, String categoryName, List<GenreResponse> genres,
		int cookMinutes, boolean quick, boolean spicy, MainType mainType, List<DishForm.IngredientLine> ingredients,
		String steps, String memo, String recipeUrl, boolean mine) {

	public static DishDetail from(Dish dish, User user) {
		return new DishDetail(dish.getId(), dish.getName(), dish.getCategory().getId(), dish.getCategory().getName(),
				dish.getGenres().stream().map(GenreResponse::from).toList(), dish.getCookMinutes(), dish.isQuick(),
				dish.isSpicy(), dish.getMainType(),
				dish.getIngredients().stream()
						.map(line -> new DishForm.IngredientLine(line.getIngredient().getName(), line.getAmount()))
						.toList(),
				dish.getSteps(), dish.getMemo(), dish.getRecipeUrl(), dish.isOwnedBy(user));
	}
}
