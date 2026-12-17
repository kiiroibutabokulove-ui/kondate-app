package com.example.kondate.config;

import com.example.kondate.entity.Category;
import com.example.kondate.entity.Dish;
import com.example.kondate.entity.Genre;
import com.example.kondate.entity.Ingredient;
import com.example.kondate.entity.MainType;
import com.example.kondate.entity.Substitute;
import com.example.kondate.repository.CategoryRepository;
import com.example.kondate.repository.DishRepository;
import com.example.kondate.repository.GenreRepository;
import com.example.kondate.repository.IngredientRepository;
import com.example.kondate.repository.SubstituteRepository;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** 起動した時に、種類・ジャンル・共通の料理・代用品を登録する。中身は resources の CSV に書く。 */
@Component
public class InitialDataLoader implements ApplicationRunner {

	private static final List<String> CATEGORIES = List.of("主菜", "副菜", "汁物");

	private static final List<String> GENRES = List.of(
			// 国・地域
			"和食", "洋食", "中華", "韓国風", "イタリアン", "フレンチ", "エスニック",
			// 料理の形
			"丼・ごはん", "麺", "パスタ", "鍋", "カレー・シチュー",
			// 使う物
			"缶詰");

	private final CategoryRepository categories;
	private final DishRepository dishes;
	private final IngredientRepository ingredients;
	private final GenreRepository genres;
	private final SubstituteRepository substitutes;

	public InitialDataLoader(CategoryRepository categories, DishRepository dishes, IngredientRepository ingredients,
			GenreRepository genres, SubstituteRepository substitutes) {
		this.categories = categories;
		this.dishes = dishes;
		this.ingredients = ingredients;
		this.genres = genres;
		this.substitutes = substitutes;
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
		readLines("initial-dishes.csv").forEach(this::saveDish);
		readLines("substitutes.csv").forEach(this::saveSubstitute);
	}

	private static List<String[]> readLines(String fileName) throws IOException {
		return new ClassPathResource(fileName).getContentAsString(StandardCharsets.UTF_8).lines()
				.skip(1) // 見出しの行
				.filter(line -> !line.isBlank())
				.map(line -> line.split(",", -1))
				.toList();
	}

	/** 1行＝「種類,料理名,分,辛い,肉魚,ジャンル;ジャンル,材料:分量;材料:分量,手順|手順,コツ,どんな味」 */
	private void saveDish(String[] cells) {
		Dish dish = dishes.findByUserIsNullAndName(cells[1]).orElseGet(() -> newDish(cells));
		// 材料・ジャンル・文章は、ファイルを直したら次の起動で新しくなる
		saveIngredients(dish, cells[6].split(";"));
		for (String genre : cells[5].split(";")) {
			dish.addGenre(genres.findByName(genre).orElseThrow());
		}
		dish.setSteps(cells[7].replace('|', '\n'));
		dish.setTip(cells[8]);
		dish.setTaste(cells[9].isEmpty() ? null : cells[9]);
		dishes.save(dish);
	}

	private Dish newDish(String[] cells) {
		Category category = categories.findByName(cells[0]).orElseThrow();
		Dish dish = new Dish(null, category, cells[1], Integer.parseInt(cells[2]), cells[3].equals("辛い"));
		dish.setMainType(switch (cells[4]) {
			case "肉" -> MainType.MEAT;
			case "魚" -> MainType.FISH;
			case "その他" -> MainType.OTHER;
			default -> null;
		});
		return dish;
	}

	/** 材料か分量が変わっていたら、入れ直す。 */
	private void saveIngredients(Dish dish, String[] items) {
		List<String> saved = dish.getIngredients().stream()
				.map(line -> line.getIngredient().getName() + ":" + line.getAmount()).toList();
		if (saved.equals(List.of(items))) {
			return;
		}
		dish.getIngredients().clear();
		dishes.saveAndFlush(dish); // 先に消しておかないと、同じ材料が2つあることになって断られる
		for (String item : items) {
			String[] nameAndAmount = item.split(":");
			dish.addIngredient(findOrCreateIngredient(nameAndAmount[0]), nameAndAmount[1]);
		}
	}

	/** 1行＝「材料,代わり,ひとこと」 */
	private void saveSubstitute(String[] cells) {
		Ingredient ingredient = findOrCreateIngredient(cells[0]);
		substitutes.findByIngredientAndName(ingredient, cells[1]).ifPresentOrElse(
				saved -> saved.setNote(cells[2]),
				() -> substitutes.save(new Substitute(ingredient, cells[1], cells[2])));
	}

	private Ingredient findOrCreateIngredient(String name) {
		return ingredients.findByName(name).orElseGet(() -> ingredients.save(new Ingredient(name)));
	}
}
