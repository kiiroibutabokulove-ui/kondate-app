package com.example.kondate.service;

import com.example.kondate.dto.DishDetail;
import com.example.kondate.dto.DislikedCheck;
import com.example.kondate.dto.DishForm;
import com.example.kondate.dto.DishSummary;
import com.example.kondate.entity.Category;
import com.example.kondate.entity.Dish;
import com.example.kondate.entity.DishIngredient;
import com.example.kondate.entity.Ingredient;
import com.example.kondate.entity.User;
import com.example.kondate.nutrition.NutritionCalculator;
import com.example.kondate.repository.CategoryRepository;
import com.example.kondate.repository.DishRepository;
import com.example.kondate.repository.GenreRepository;
import com.example.kondate.repository.IngredientRepository;
import com.example.kondate.repository.SubstituteRepository;
import com.example.kondate.repository.WeeklyPlanRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DishService {

	private static final String MAIN_DISH = "主菜";

	private final DishRepository dishes;
	private final CategoryRepository categories;
	private final GenreRepository genres;
	private final IngredientRepository ingredients;
	private final SubstituteRepository substitutes;
	private final WeeklyPlanRepository plans;
	private final NutritionCalculator nutritionCalculator;

	public DishService(DishRepository dishes, CategoryRepository categories, GenreRepository genres,
			IngredientRepository ingredients, SubstituteRepository substitutes,
			WeeklyPlanRepository plans, NutritionCalculator nutritionCalculator) {
		this.dishes = dishes;
		this.categories = categories;
		this.genres = genres;
		this.ingredients = ingredients;
		this.substitutes = substitutes;
		this.plans = plans;
		this.nutritionCalculator = nutritionCalculator;
	}

	@Transactional(readOnly = true)
	public List<DishSummary> search(User user, Long categoryId, Long genreId, Integer maxMinutes, Boolean spicy,
			Boolean adventurous, String ingredient) {
		if (maxMinutes != null && maxMinutes < 1) {
			throw new BadInputException("調理時間は1分以上にしてください");
		}
		return dishes.search(user, categoryId, genreId, maxMinutes, spicy, adventurous, emptyToNull(ingredient))
				.stream()
				.map(dish -> DishSummary.from(dish, user))
				.toList();
	}

	@Transactional(readOnly = true)
	public DishDetail detail(User user, Long id) {
		return toDetail(findVisible(user, id), user);
	}

	/** 苦手な食材の言葉が、どの材料に当たり、何品の料理が外れるか。 */
	@Transactional(readOnly = true)
	public DislikedCheck checkDisliked(User user, List<String> words) {
		List<Dish> visible = dishes.search(user, null, null, null, null, null, null);
		List<String> names = visible.stream().flatMap(dish -> dish.getIngredients().stream())
				.map(line -> line.getIngredient().getName()).distinct().toList();
		List<String> cleaned = IngredientWords.clean(words);
		List<DislikedCheck.Match> matches = cleaned.stream().map(word -> new DislikedCheck.Match(word,
				names.stream().filter(name -> IngredientWords.matches(word, name)).toList())).toList();
		int excluded = (int) visible.stream().filter(dish -> IngredientWords.uses(dish, cleaned)).count();
		return new DislikedCheck(matches, excluded, visible.size());
	}

	/** 家族の人数分の量にした料理。自分で書いた作り方の文は、変えずにそのまま出す。 */
	@Transactional(readOnly = true)
	public DishDetail detailForFamily(User user, Long id) {
		DishDetail dish = detail(user, id);
		Portion portion = new Portion(user.getFamilySize());
		return dish.withAmounts(portion::amount, dish.mine() ? dish.steps() : portion.steps(dish.steps()));
	}

	@Transactional
	public DishDetail create(User user, DishForm form) {
		Dish dish = new Dish(user, findCategory(form), form.name().strip(), form.cookMinutes(), form.spicy());
		fill(dish, form);
		return toDetail(dishes.save(dish), user);
	}

	@Transactional
	public DishDetail update(User user, Long id, DishForm form) {
		Dish dish = findEditable(user, id);
		Category category = findCategory(form);
		if (!dish.getCategory().equals(category)) {
			plans.removeDish(dish); // 主菜の欄に副菜が残らないようにする
			dish = findEditable(user, id);
		}
		dish.changeBasics(category, form.name().strip(), form.cookMinutes(), form.spicy());
		dish.getGenres().clear();
		dish.getIngredients().clear();
		dishes.flush(); // 古い材料を先に消してから、新しい材料を入れる
		fill(dish, form);
		return toDetail(dish, user);
	}

	@Transactional
	public void delete(User user, Long id) {
		Dish dish = findEditable(user, id);
		plans.removeDish(dish); // 献立に入っていたら、その欄を空にする
		dishes.deleteById(id);
	}

	/** 料理に、材料ごとの代用品を付けて返す。 */
	private DishDetail toDetail(Dish dish, User user) {
		List<Ingredient> used = dish.getIngredients().stream().map(DishIngredient::getIngredient).toList();
		Map<Long, List<DishDetail.SubstituteDetail>> found = substitutes.findByIngredientInOrderById(used).stream()
				.collect(Collectors.groupingBy(s -> s.getIngredient().getId(),
						Collectors.mapping(s -> new DishDetail.SubstituteDetail(s.getName(), s.getNote()),
								Collectors.toList())));
		return DishDetail.from(dish, user, found, nutritionCalculator.calculate(dish));
	}

	/** 共通の料理か自分の料理を探す。他の家庭の料理は、あることも教えない。 */
	private Dish findVisible(User user, Long id) {
		return dishes.findById(id)
				.filter(dish -> dish.isCommon() || dish.isOwnedBy(user))
				.orElseThrow(() -> new NotFoundException("料理が見つかりません"));
	}

	private Dish findEditable(User user, Long id) {
		Dish dish = findVisible(user, id);
		if (dish.isCommon()) {
			throw new ForbiddenException("最初から入っている料理は、変更や削除ができません");
		}
		return dish;
	}

	private Category findCategory(DishForm form) {
		return categories.findById(form.categoryId())
				.orElseThrow(() -> new BadInputException("種類を選んでください"));
	}

	/** ジャンル・材料・作り方などを入れる。 */
	private void fill(Dish dish, DishForm form) {
		if (form.genreIds() != null) {
			genres.findAllById(form.genreIds()).forEach(dish::addGenre);
		}
		dish.setMainType(dish.getCategory().getName().equals(MAIN_DISH) ? form.mainType() : null);
		dish.setSteps(emptyToNull(form.steps()));
		dish.setMemo(emptyToNull(form.memo()));
		dish.setRecipeUrl(emptyToNull(form.recipeUrl()));
		mergeSameIngredients(form.ingredients()).forEach((name, amount) ->
				dish.addIngredient(findOrCreateIngredient(name), emptyToNull(amount)));
	}

	/** 同じ材料が2行あれば「2個＋1個」のように1つにまとめる。名前が空の行は無視する。 */
	private static Map<String, String> mergeSameIngredients(List<DishForm.IngredientLine> lines) {
		Map<String, String> merged = new LinkedHashMap<>();
		if (lines == null) {
			return merged;
		}
		for (DishForm.IngredientLine line : lines) {
			String name = emptyToNull(line.name());
			if (name == null) {
				continue;
			}
			String amount = line.amount() == null ? "" : line.amount().strip();
			merged.merge(name, amount, (a, b) -> a.isEmpty() || b.isEmpty() ? a + b : a + "＋" + b);
		}
		if (merged.values().stream().anyMatch(amount -> amount.length() > 100)) {
			throw new BadInputException("同じ材料の行が多すぎます。1行にまとめてください");
		}
		return merged;
	}

	private Ingredient findOrCreateIngredient(String name) {
		return ingredients.findByName(name).orElseGet(() -> ingredients.save(new Ingredient(name)));
	}

	private static String emptyToNull(String text) {
		return text == null || text.isBlank() ? null : text.strip();
	}
}
