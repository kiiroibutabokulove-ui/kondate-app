package com.example.kondate.service;

import com.example.kondate.dto.DishSummary;
import com.example.kondate.entity.User;
import com.example.kondate.repository.DishRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DishService {

	private final DishRepository dishes;

	public DishService(DishRepository dishes) {
		this.dishes = dishes;
	}

	@Transactional(readOnly = true)
	public List<DishSummary> search(User user, Long categoryId, Long genreId, Integer maxMinutes, Boolean spicy,
			String ingredient) {
		if (maxMinutes != null && maxMinutes < 1) {
			throw new BadInputException("調理時間は1分以上にしてください");
		}
		String ingredientName = ingredient == null || ingredient.isBlank() ? null : ingredient.strip();
		return dishes.search(user, categoryId, genreId, maxMinutes, spicy, ingredientName).stream()
				.map(dish -> DishSummary.from(dish, user))
				.toList();
	}
}
