package com.example.kondate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.kondate.entity.Dish;
import com.example.kondate.entity.Ingredient;
import com.example.kondate.repository.CategoryRepository;
import com.example.kondate.repository.DishRepository;
import com.example.kondate.repository.IngredientRepository;
import com.example.kondate.repository.UserRepository;
import com.example.kondate.repository.WeeklyPlanRepository;
import com.jayway.jsonpath.JsonPath;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.ResultActions;

/** 今日を 2026-12-17（木）として確かめる。 */
class PlanApiTest extends ApiTestSupport {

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

	MockHttpSession hanako;

	@BeforeEach
	void 準備() throws Exception {
		setToday("2026-12-17");
		hanako = signup("hanako");
	}

	private void setToday(String date) {
		org.mockito.Mockito.when(clock.getZone()).thenReturn(ZoneId.of("Asia/Tokyo"));
		org.mockito.Mockito.when(clock.instant()).thenReturn(Instant.parse(date + "T03:00:00Z"));
	}

	private ResultActions find(String week, MockHttpSession session) throws Exception {
		return mvc.perform(get("/api/plans").param("week", week).session(session));
	}

	private ResultActions generate(String week, String json) throws Exception {
		return mvc.perform(withCsrf(post("/api/plans/generate").param("week", week)).session(hanako)
				.contentType(MediaType.APPLICATION_JSON).content(json));
	}

	private ResultActions settings(String json) throws Exception {
		return mvc.perform(withCsrf(put("/api/me/settings")).session(hanako)
				.contentType(MediaType.APPLICATION_JSON).content(json));
	}

	private static String body(ResultActions result) throws Exception {
		return result.andReturn().getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
	}

	@Test
	void 作る前は空で返る() throws Exception {
		find("this", hanako).andExpect(status().isOk()).andExpect(jsonPath("$.startDate").value("2026-12-14"))
				.andExpect(jsonPath("$.days", hasSize(0)));
		find("next", hanako).andExpect(jsonPath("$.startDate").value("2026-12-21"));
	}

	@Test
	void 来週は7日分が全部埋まり開き直しても同じ() throws Exception {
		String made = body(generate("next", "{}").andExpect(status().isOk()).andExpect(jsonPath("$.days", hasSize(7)))
				.andExpect(jsonPath("$.hasRepeat").value(false))
				.andExpect(jsonPath("$.days[0].meal.nutrition.kcal").isNumber())
				.andExpect(jsonPath("$.days[0].meal.balance.fat.percent").isNumber())
				.andExpect(jsonPath("$.days[0].meal.unknownDishes", hasSize(0))));
		List<Integer> ids = JsonPath.read(made, "$.days[*].items[*].dish.id");
		assertThat(ids).hasSize(21).doesNotContainNull();
		assertThat(JsonPath.<List<Integer>>read(body(find("next", hanako)), "$.days[*].items[*].dish.id")).isEqualTo(ids);
		assertThat(JsonPath.<List<String>>read(made, "$.days[0].items[*].categoryName")).containsExactly("主菜", "副菜", "汁物");
		find("this", hanako).andExpect(jsonPath("$.days", hasSize(0)));
	}

	@Test
	void 今週は今日から作り過ぎた日は変えない() throws Exception {
		setToday("2026-12-14");
		String monday = body(generate("this", "{}"));
		setToday("2026-12-17");
		String thursday = body(generate("this", "{}"));
		for (int day = 0; day < 3; day++) {
			String path = "$.days[" + day + "].items[*].dish.id";
			assertThat(JsonPath.<List<Integer>>read(thursday, path)).isEqualTo(JsonPath.read(monday, path));
		}
		assertThat(JsonPath.<List<Boolean>>read(thursday, "$.days[*].past"))
				.containsExactly(true, true, true, false, false, false, false);
		assertThat(plans.findAll()).hasSize(1);
	}

	@Test
	void 使いたい食材と家族の条件が効く() throws Exception {
		settings("{\"familySize\":4,\"noSpicy\":true,\"weekdayMaxMinutes\":20,\"adventurousPerWeek\":0}").andExpect(status().isOk())
				.andExpect(jsonPath("$.weekdayMaxMinutes").value(20));
		String made = body(generate("next", "{\"ingredients\":[\" もやし \",\"\",\"ドリアン\"]}")
				.andExpect(jsonPath("$.unusedIngredients[0]").value("ドリアン"))
				.andExpect(jsonPath("$.unusedIngredients", hasSize(1))));
		assertThat(JsonPath.<List<Boolean>>read(made, "$.days[*].items[*].dish.spicy")).containsOnly(false);
		assertThat(JsonPath.<List<Integer>>read(made, "$.days[0:5].items[*].dish.cookMinutes")).allMatch(m -> m <= 20);
		assertThat(JsonPath.<List<String>>read(made, "$.days[*].items[*].dish.taste")).containsOnlyNulls();
	}

	@Test
	void 家族の条件は空なら上限なしでおかしな値は断る() throws Exception {
		settings("{\"familySize\":4,\"noSpicy\":false,\"weekdayMaxMinutes\":null,\"adventurousPerWeek\":2}").andExpect(status().isOk())
				.andExpect(jsonPath("$.weekdayMaxMinutes").doesNotExist());
		settings("{\"familySize\":4,\"noSpicy\":false,\"weekdayMaxMinutes\":0,\"adventurousPerWeek\":1}").andExpect(status().isBadRequest());
		settings("{\"familySize\":4,\"noSpicy\":false,\"adventurousPerWeek\":3}").andExpect(status().isBadRequest());
		settings("{\"familySize\":0,\"noSpicy\":false,\"adventurousPerWeek\":1}").andExpect(status().isBadRequest());
		settings("{\"familySize\":11,\"noSpicy\":false,\"adventurousPerWeek\":1}").andExpect(status().isBadRequest());
		settings("{\"noSpicy\":false,\"adventurousPerWeek\":1}").andExpect(status().isBadRequest());
	}

	@Test
	void 苦手な食材を使う料理はおまかせで出ない() throws Exception {
		settings("{\"familySize\":4,\"noSpicy\":false,\"adventurousPerWeek\":2,\"dislikedIngredients\":[\" 人参 \",\"\",\"キノコ\",\"人参\"]}")
				.andExpect(status().isOk()).andExpect(jsonPath("$.dislikedIngredients", contains("人参", "キノコ")));
		mvc.perform(get("/api/me").session(hanako)).andExpect(jsonPath("$.dislikedIngredients", contains("人参", "キノコ")));
		for (int i = 0; i < 5; i++) {
			List<Integer> ids = JsonPath.read(body(generate("next", "{}")), "$.days[*].items[*].dish.id");
			assertThat(ids).hasSize(21).allSatisfy(id -> assertThat(dishes.findById(id.longValue()).orElseThrow()
					.getIngredients()).noneMatch(line -> List.of("にんじん", "しめじ", "えのき", "マッシュルーム")
							.contains(line.getIngredient().getName())));
		}
		int item = JsonPath.read(body(find("next", hanako)), "$.days[0].items[0].id");
		Long carrot = dishes.findByUserIsNullAndName("肉じゃが").orElseThrow().getId();
		change(item, carrot, hanako).andExpect(status().isOk()); // 自分で選ぶ時は入れられる
		settings("{\"familySize\":4,\"noSpicy\":false,\"adventurousPerWeek\":1}")
				.andExpect(jsonPath("$.dislikedIngredients", hasSize(0)));
		String many = "\"a\",".repeat(20) + "\"a\"";
		settings("{\"familySize\":4,\"noSpicy\":false,\"adventurousPerWeek\":1,\"dislikedIngredients\":[" + many + "]}")
				.andExpect(status().isBadRequest());
	}

	@Test
	void 苦手な食材で何が外れるかを先に見られる() throws Exception {
		mvc.perform(get("/api/dishes/disliked-check").param("words", "キノコ", "ドリアン").session(hanako))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.matches[0].ingredients", containsInAnyOrder("しめじ", "えのき", "マッシュルーム")))
				.andExpect(jsonPath("$.matches[1].ingredients", hasSize(0)))
				.andExpect(jsonPath("$.excludedDishes").value(greaterThan(5)));
		mvc.perform(get("/api/dishes/disliked-check").param("words", "なす")).andExpect(status().isUnauthorized());
	}

	@Test
	void 週の指定や食材の数がおかしければ断る() throws Exception {
		find("last", hanako).andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").isNotEmpty());
		generate("next", "{\"ingredients\":[\"a\",\"b\",\"c\",\"d\",\"e\",\"f\"]}").andExpect(status().isBadRequest());
	}

	@Test
	void 他の家庭の献立は見えず料理も混ざらない() throws Exception {
		MockHttpSession taro = signup("taro");
		Dish secret = new Dish(users.findByUsername("taro").orElseThrow(), categories.findByName("主菜").orElseThrow(),
				"太郎のひみつ丼", 10, false);
		secret.addIngredient(ingredients.save(new Ingredient("ひみつの粉")), "少々");
		dishes.saveAndFlush(secret);
		generate("next", "{\"ingredients\":[\"ひみつの粉\"]}").andExpect(jsonPath("$.unusedIngredients[0]").value("ひみつの粉"));
		find("next", taro).andExpect(jsonPath("$.days", hasSize(0)));
	}

	@Test
	void 献立に入っている料理の種類を変えると欄が空になる() throws Exception {
		Dish dish = new Dish(users.findByUsername("hanako").orElseThrow(), categories.findByName("主菜").orElseThrow(),
				"花子の特製", 10, false);
		dish.addIngredient(ingredients.save(new Ingredient("花子の粉")), "少々");
		Long id = dishes.saveAndFlush(dish).getId();
		generate("next", "{\"ingredients\":[\"花子の粉\"]}").andExpect(jsonPath("$.days[0].items[0].dish.id").value(id));
		String json = "{\"name\":\"花子の特製\",\"categoryId\":%d,\"cookMinutes\":10,\"spicy\":false}"
				.formatted(categories.findByName("副菜").orElseThrow().getId());
		mvc.perform(withCsrf(put("/api/dishes/" + id)).session(hanako).contentType(MediaType.APPLICATION_JSON)
				.content(json)).andExpect(status().isOk()).andExpect(jsonPath("$.categoryName").value("副菜"));
		find("next", hanako).andExpect(jsonPath("$.days[0].items[0].dish").doesNotExist());
	}

	private ResultActions change(Object itemId, Object dishId, MockHttpSession session) throws Exception {
		return mvc.perform(withCsrf(put("/api/plans/items/" + itemId)).session(session)
				.contentType(MediaType.APPLICATION_JSON).content("{\"dishId\":" + dishId + "}"));
	}

	private ResultActions changeAtRandom(Object itemId, MockHttpSession session) throws Exception {
		return mvc.perform(withCsrf(post("/api/plans/items/" + itemId + "/random")).session(session));
	}

	@Test
	void 選んだ料理に1品だけ差し替えられる() throws Exception {
		List<Integer> before = JsonPath.read(body(generate("next", "{}")), "$.days[*].items[*].dish.id");
		int item = JsonPath.read(body(find("next", hanako)), "$.days[1].items[0].id");
		Long dish = dishes.findByUserIsNullAndName("とんかつ").orElseThrow().getId();
		change(item, dish, hanako).andExpect(status().isOk())
				.andExpect(jsonPath("$.days[1].items[0].dish.name").value("とんかつ"));
		List<Integer> after = JsonPath.read(body(find("next", hanako)), "$.days[*].items[*].dish.id");
		before.set(3, dish.intValue());
		assertThat(after).isEqualTo(before);
	}

	@Test
	void なしにすると残りの料理で栄養を計算する() throws Exception {
		List<Integer> items = JsonPath.read(body(generate("next", "{}")), "$.days[0].items[*].id");
		change(items.get(2), null, hanako).andExpect(status().isOk())
				.andExpect(jsonPath("$.days[0].items[2].dish").doesNotExist())
				.andExpect(jsonPath("$.days[0].meal.nutrition.kcal").isNumber());
		change(items.get(0), null, hanako);
		change(items.get(1), null, hanako).andExpect(jsonPath("$.days[0].meal").doesNotExist());
		changeAtRandom(items.get(0), hanako).andExpect(jsonPath("$.days[0].items[0].dish.name").isNotEmpty());
	}

	@Test
	void おまかせで差し替えると家族の条件に合う別の料理になる() throws Exception {
		settings("{\"familySize\":4,\"noSpicy\":true,\"weekdayMaxMinutes\":20,\"adventurousPerWeek\":0}");
		int item = JsonPath.read(body(generate("next", "{}")), "$.days[0].items[0].id");
		int current = JsonPath.read(body(find("next", hanako)), "$.days[0].items[0].dish.id");
		for (int i = 0; i < 20; i++) {
			String changed = body(changeAtRandom(item, hanako).andExpect(status().isOk())
					.andExpect(jsonPath("$.hasRepeat").value(false))
					.andExpect(jsonPath("$.days[0].items[0].dish.spicy").value(false))
					.andExpect(jsonPath("$.days[0].items[0].dish.categoryName").value("主菜")));
			int next = JsonPath.read(changed, "$.days[0].items[0].dish.id");
			assertThat(next).isNotEqualTo(current);
			assertThat(JsonPath.<Integer>read(changed, "$.days[0].items[0].dish.cookMinutes")).isLessThanOrEqualTo(20);
			current = next;
		}
	}

	@Test
	void 差し替えられない時は断る() throws Exception {
		MockHttpSession taro = signup("taro");
		Dish secret = dishes.saveAndFlush(new Dish(users.findByUsername("taro").orElseThrow(),
				categories.findByName("主菜").orElseThrow(), "太郎のひみつ丼", 10, false));
		int item = JsonPath.read(body(generate("this", "{}")), "$.days[6].items[0].id");
		Long soup = dishes.findByUserIsNullAndName("豚汁").orElseThrow().getId();
		Long main = dishes.findByUserIsNullAndName("とんかつ").orElseThrow().getId();

		change(item, soup, hanako).andExpect(status().isBadRequest()); // 主菜の欄に汁物
		change(item, secret.getId(), hanako).andExpect(status().isNotFound()); // 他の家庭の料理
		change(item, 999999, hanako).andExpect(status().isNotFound());
		change(item, main, taro).andExpect(status().isNotFound()); // 他の家庭の献立
		changeAtRandom(item, taro).andExpect(status().isNotFound());
		change(999999, main, hanako).andExpect(status().isNotFound());

		int monday = JsonPath.read(body(find("this", hanako)), "$.days[0].items[0].id");
		change(monday, main, hanako).andExpect(status().isBadRequest()); // 過ぎた日
		changeAtRandom(monday, hanako).andExpect(status().isBadRequest());
	}

	@Test
	void 栄養を計算できない料理があればその名前を返す() throws Exception {
		Dish dish = new Dish(users.findByUsername("hanako").orElseThrow(), categories.findByName("主菜").orElseThrow(),
				"花子の特製", 10, false);
		dish.addIngredient(ingredients.save(new Ingredient("花子の粉")), "少々");
		Long id = dishes.saveAndFlush(dish).getId();
		generate("next", "{\"ingredients\":[\"花子の粉\"]}")
				.andExpect(jsonPath("$.days[0].meal.unknownDishes[0]").value("花子の特製"))
				.andExpect(jsonPath("$.days[0].meal.balance").doesNotExist());
		mvc.perform(get("/api/dishes/" + id).session(hanako))
				.andExpect(jsonPath("$.nutrition.unknownIngredients[0]").value("花子の粉"));
	}

	@Test
	void 献立に入っている料理を消すと欄が空になる() throws Exception {
		Dish dish = new Dish(users.findByUsername("hanako").orElseThrow(), categories.findByName("主菜").orElseThrow(),
				"花子の特製", 10, false);
		dish.addIngredient(ingredients.save(new Ingredient("花子の粉")), "少々");
		Long id = dishes.saveAndFlush(dish).getId();
		generate("next", "{\"ingredients\":[\"花子の粉\"]}").andExpect(jsonPath("$.days[0].items[0].dish.id").value(id));
		mvc.perform(withCsrf(delete("/api/dishes/" + id)).session(hanako)).andExpect(status().isNoContent());
		find("next", hanako).andExpect(jsonPath("$.days[0].items[0].dish").doesNotExist())
				.andExpect(jsonPath("$.days[0].items", hasSize(3)));
	}
}
