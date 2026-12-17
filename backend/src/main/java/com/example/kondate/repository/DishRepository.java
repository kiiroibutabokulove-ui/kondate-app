package com.example.kondate.repository;

import com.example.kondate.entity.Dish;
import com.example.kondate.entity.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface DishRepository extends JpaRepository<Dish, Long> {

	/** 共通の料理を名前で探す。 */
	Optional<Dish> findByUserIsNullAndName(String name);

	/** 共通の料理と自分の料理から、条件に合うものを探す。null の条件は無視する。 */
	@Query("""
			select d from Dish d join fetch d.category c
			where (d.user is null or d.user = :user)
			  and (:categoryId is null or c.id = :categoryId)
			  and (:genreId is null or exists (select 1 from d.genres g where g.id = :genreId))
			  and (:maxMinutes is null or d.cookMinutes <= :maxMinutes)
			  and (:spicy is null or d.spicy = :spicy)
			  and (:adventurous is null or (:adventurous = true and d.taste is not null)
			        or (:adventurous = false and d.taste is null))
			  and (:ingredient is null or exists (
			        select 1 from DishIngredient di
			        where di.dish = d and locate(:ingredient, di.ingredient.name) > 0))
			order by c.id, d.id
			""")
	List<Dish> search(User user, Long categoryId, Long genreId, Integer maxMinutes, Boolean spicy, Boolean adventurous,
			String ingredient);
}
