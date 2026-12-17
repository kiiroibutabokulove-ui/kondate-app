package com.example.kondate.dto;

import com.example.kondate.entity.Dish;
import com.example.kondate.entity.Genre;
import com.example.kondate.entity.User;
import java.util.List;

/** 一覧に出す料理1品分。mine は自分が登録した料理かどうか。 */
public record DishSummary(Long id, String name, Long categoryId, String categoryName, List<String> genres, int cookMinutes,
		boolean quick, boolean spicy, String taste, boolean mine) {

	public static DishSummary from(Dish dish, User user) {
		return new DishSummary(dish.getId(), dish.getName(), dish.getCategory().getId(), dish.getCategory().getName(),
				dish.getGenres().stream().map(Genre::getName).toList(), dish.getCookMinutes(), dish.isQuick(), dish.isSpicy(), dish.getTaste(), dish.isOwnedBy(user));
	}
}
