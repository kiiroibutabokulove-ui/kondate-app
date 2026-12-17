package com.example.kondate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.kondate.entity.Dish;
import com.example.kondate.entity.Ingredient;
import com.example.kondate.entity.PlanItem;
import com.example.kondate.entity.User;
import com.example.kondate.entity.WeeklyPlan;
import com.example.kondate.nutrition.Food;
import com.example.kondate.nutrition.FoodTable;
import com.example.kondate.repository.CategoryRepository;
import com.example.kondate.repository.DishRepository;
import com.example.kondate.repository.IngredientRepository;
import com.example.kondate.repository.UserRepository;
import com.example.kondate.repository.WeeklyPlanRepository;
import com.jayway.jsonpath.JsonPath;
import jakarta.persistence.EntityManager;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.ResultActions;

/** 今日を 2026-12-17（木）として確かめる。 */
class ShoppingApiTest extends ApiTestSupport {

	private static final LocalDate MONDAY = LocalDate.of(2026, 12, 14);

	@MockitoBean
	Clock clock;
	@Autowired
	UserRepository users;
	@Autowired
	DishRepository dishes;
	@Autowired
	CategoryRepository categories;
	@Autowired
	IngredientRepository ingredients;
	@Autowired
	WeeklyPlanRepository plans;
	@Autowired
	FoodTable foods;
	@Autowired
	EntityManager em;

	MockHttpSession hanako;

	@BeforeEach
	void 準備() throws Exception {
		Mockito.when(clock.getZone()).thenReturn(ZoneId.of("Asia/Tokyo"));
		Mockito.when(clock.instant()).thenReturn(Instant.parse("2026-12-17T03:00:00Z"));
		hanako = signup("hanako");
		// 水曜（過ぎた日）・木曜・金曜の主菜
		WeeklyPlan plan = new WeeklyPlan(user("hanako"), MONDAY, categories.findAllByOrderById());
		setDish(plan, 2, 0, "とんかつ");
		setDish(plan, 3, 0, "豚の生姜焼き");
		setDish(plan, 4, 0, "肉じゃが");
		plans.save(plan);
	}

	private User user(String name) {
		return users.findByUsername(name).orElseThrow();
	}

	private Dish dish(String name) {
		return dishes.findByUserIsNullAndName(name).orElseThrow();
	}

	private void setDish(WeeklyPlan plan, int day, int column, String dish) {
		item(plan, day, column).setDish(dish(dish));
	}

	private static PlanItem item(WeeklyPlan plan, int day, int column) {
		return plan.getItems().stream().filter(i -> i.getDayIndex() == day).toList().get(column);
	}

	/** 次の通信と同じように、データベースから読み直させる。 */
	private void nextRequest() {
		em.flush();
		em.clear();
	}

	private String list(String week, MockHttpSession session) throws Exception {
		nextRequest();
		return mvc.perform(get("/api/plans/shopping-list").param("week", week).session(session))
				.andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
	}

	private Map<String, Object> find(String json, String name) {
		return JsonPath.<List<Map<String, Object>>>read(json, "$.sections[*].items[?(@.name == '" + name + "')]")
				.getFirst();
	}

	private ResultActions check(Long ingredientId, boolean bought, String week, MockHttpSession session)
			throws Exception {
		nextRequest();
		return mvc.perform(withCsrf(put("/api/plans/shopping-list/" + ingredientId)).param("week", week)
				.session(session).contentType(MediaType.APPLICATION_JSON).content("{\"bought\":" + bought + "}"));
	}

	private Long id(String ingredient) {
		return ingredients.findByName(ingredient).orElseThrow().getId();
	}

	@Test
	void 今日からの材料を売り場ごとに合計する() throws Exception {
		String json = list("this", hanako);
		Map<String, Object> onion = find(json, "玉ねぎ");
		assertThat(onion.get("dishNames")).isEqualTo(List.of("豚の生姜焼き", "肉じゃが"));
		assertThat(onion).containsEntry("bought", false).containsEntry("partlyBought", false);
		assertThat((String) onion.get("amount")).endsWith("個").isNotEqualTo("1個");
		assertThat(JsonPath.<List<String>>read(json, "$.sections[*].items[*].name"))
				.contains("しょうゆ", "じゃがいも").doesNotHaveDuplicates()
				.doesNotContain("豚ロース厚切り肉", "パン粉"); // 過ぎた水曜の、とんかつの材料
		List<String> shops = JsonPath.read(json, "$.sections[*].shop");
		assertThat(shops).startsWith("野菜・きのこ・果物").endsWith("調味料・油・粉");
	}

	@Test
	void チェックを付けたり外したりできる() throws Exception {
		check(id("玉ねぎ"), true, "this", hanako).andExpect(status().isNoContent());
		assertThat(find(list("this", hanako), "玉ねぎ")).containsEntry("bought", true);
		assertThat(find(list("this", hanako), "しょうゆ")).containsEntry("bought", false);
		check(id("玉ねぎ"), false, "this", hanako).andExpect(status().isNoContent());
		assertThat(find(list("this", hanako), "玉ねぎ")).containsEntry("bought", false);
	}

	@Test
	void 買ったあとで料理を変えると足りない分だけが残る() throws Exception {
		check(id("玉ねぎ"), true, "this", hanako);
		nextRequest();
		WeeklyPlan plan = plans.findByUserAndStartDate(user("hanako"), MONDAY).orElseThrow();
		setDish(plan, 3, 0, "豚の生姜焼き"); // 同じ料理なら、印は残る
		assertThat(find(list("this", hanako), "玉ねぎ")).containsEntry("bought", true);

		plan = plans.findByUserAndStartDate(user("hanako"), MONDAY).orElseThrow();
		setDish(plan, 3, 0, "親子丼");
		Map<String, Object> onion = find(list("this", hanako), "玉ねぎ");
		assertThat(onion).containsEntry("bought", false).containsEntry("partlyBought", true);
		assertThat(onion.get("amount")).isEqualTo(dish("親子丼").getIngredients().stream()
				.filter(line -> line.getIngredient().getName().equals("玉ねぎ")).findFirst().orElseThrow().getAmount());
	}

	@Test
	void 表に無い材料はその他に入り献立が無い週は空になる() throws Exception {
		Dish mine = new Dish(user("hanako"), categories.findByName("主菜").orElseThrow(), "花子の特製", 10, false);
		mine.addIngredient(ingredients.save(new Ingredient("花子の粉")), null);
		mine.addIngredient(ingredients.findByName("水").orElseGet(() -> ingredients.save(new Ingredient("水"))), "200ml");
		dishes.save(mine);
		item(plans.findByUserAndStartDate(user("hanako"), MONDAY).orElseThrow(), 5, 0).setDish(mine);
		String json = list("this", hanako);
		assertThat(JsonPath.<List<String>>read(json, "$.sections[*].shop")).endsWith("その他");
		assertThat(find(json, "花子の粉")).containsEntry("amount", "");
		assertThat(JsonPath.<List<String>>read(json, "$.sections[*].items[*].name")).doesNotContain("水");

		mvc.perform(get("/api/plans/shopping-list").param("week", "next").session(hanako))
				.andExpect(jsonPath("$.planned").value(false)).andExpect(jsonPath("$.sections", hasSize(0)));
	}

	@Test
	void 他の家庭の買い物リストには触れない() throws Exception {
		MockHttpSession taro = signup("taro");
		assertThat(JsonPath.<Boolean>read(list("this", taro), "$.planned")).isFalse();
		check(id("玉ねぎ"), true, "this", taro).andExpect(status().isNotFound());
		assertThat(find(list("this", hanako), "玉ねぎ")).containsEntry("bought", false);
		check(id("パン粉"), true, "this", hanako).andExpect(status().isNotFound()); // リストに無い材料
		check(id("玉ねぎ"), true, "last", hanako).andExpect(status().isBadRequest());
	}

	@Test
	void 共通の料理の材料にはすべて売り場がある() {
		assertThat(dishes.findAll()).flatExtracting(Dish::getIngredients)
				.extracting(line -> foods.find(line.getIngredient().getName())).doesNotContainNull()
				.extracting(Food::shop).isSubsetOf("野菜・きのこ・果物", "豆腐・練り物・漬物", "魚", "肉・ハム", "卵・乳製品",
						"米・パン・麺", "缶詰・乾物", "冷凍食品", "調味料・油・粉");
	}
}
