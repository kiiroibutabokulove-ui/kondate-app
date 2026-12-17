package com.example.kondate.config;

import com.example.kondate.entity.Category;
import com.example.kondate.entity.Dish;
import com.example.kondate.entity.Genre;
import com.example.kondate.entity.Ingredient;
import com.example.kondate.entity.MainType;
import com.example.kondate.repository.CategoryRepository;
import com.example.kondate.repository.DishRepository;
import com.example.kondate.repository.GenreRepository;
import com.example.kondate.repository.IngredientRepository;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** 起動した時に、まだ無い種類・ジャンル・共通の料理を登録する。料理は initial-dishes.csv に書く。 */
@Component
public class InitialDataLoader implements ApplicationRunner {

	private static final List<String> CATEGORIES = List.of("主菜", "副菜", "汁物");

	private static final List<String> GENRES = List.of(
			// 国・地域
			"和食", "洋食", "中華", "韓国風", "イタリアン", "フレンチ", "エスニック",
			// 料理の形
			"丼・ごはん", "麺", "パスタ", "鍋", "カレー・シチュー");

	private final CategoryRepository categories;
	private final DishRepository dishes;
	private final IngredientRepository ingredients;
	private final GenreRepository genres;

	public InitialDataLoader(CategoryRepository categories, DishRepository dishes, IngredientRepository ingredients,
			GenreRepository genres) {
		this.categories = categories;
		this.dishes = dishes;
		this.ingredients = ingredients;
		this.genres = genres;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) throws IOException {
		for (String name : CATEGORIES) {
			categories.findByName(name).orElseGet(() -> categories.save(new Category(name)));
		}
		for (String name : GENRES) {
			genres.findByName(name).orElseGet(() -> genres.save(new Genre(name)));
		}
		new ClassPathResource("initial-dishes.csv").getContentAsString(StandardCharsets.UTF_8).lines()
				.skip(1) // 見出しの行
				.filter(line -> !line.isBlank())
				.map(line -> line.split(","))
				.forEach(this::saveDish);
	}

	/** 1行＝「種類,料理名,分,辛い,肉魚,ジャンル;ジャンル,材料:分量;材料:分量,手順|手順」 */
	private void saveDish(String[] cells) {
		String steps = cells[7].replace('|', '\n');
		Dish saved = dishes.findByUserIsNullAndName(cells[1]).orElse(null);
		if (saved != null) {
			saved.setSteps(steps);
			return;
		}
		Category category = categories.findByName(cells[0]).orElseThrow();
		Dish dish = new Dish(null, category, cells[1], Integer.parseInt(cells[2]), cells[3].equals("辛い"));
		dish.setSteps(steps);
		dish.setMainType(switch (cells[4]) {
			case "肉" -> MainType.MEAT;
			case "魚" -> MainType.FISH;
			case "その他" -> MainType.OTHER;
			default -> null;
		});
		for (String genre : cells[5].split(";")) {
			dish.addGenre(genres.findByName(genre).orElseThrow());
		}
		for (String item : cells[6].split(";")) {
			String[] nameAndAmount = item.split(":");
			Ingredient ingredient = ingredients.findByName(nameAndAmount[0])
					.orElseGet(() -> ingredients.save(new Ingredient(nameAndAmount[0])));
			dish.addIngredient(ingredient, nameAndAmount[1]);
		}
		dishes.save(dish);
	}
}
