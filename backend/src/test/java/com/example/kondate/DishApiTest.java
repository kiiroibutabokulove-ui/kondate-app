package com.example.kondate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.kondate.config.InitialDataLoader;
import com.example.kondate.entity.Dish;
import com.example.kondate.repository.CategoryRepository;
import com.example.kondate.repository.DishRepository;
import com.example.kondate.repository.GenreRepository;
import com.example.kondate.repository.SubstituteRepository;
import com.jayway.jsonpath.JsonPath;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

class DishApiTest extends ApiTestSupport {

	@Autowired
	DishRepository dishes;
	@Autowired
	CategoryRepository categories;
	@Autowired
	GenreRepository genres;
	@Autowired
	SubstituteRepository substitutes;
	@Autowired
	InitialDataLoader loader;

	MockHttpSession hanako;
	Long commonDishId;

	@BeforeEach
	void 準備() throws Exception {
		hanako = signup("hanako");
		commonDishId = dishes.findAll().stream().filter(d -> d.getName().equals("豚の生姜焼き")).findFirst()
				.map(Dish::getId).orElseThrow();
	}

	private String json(String name, String minutes, String ingredients, String url) {
		return """
				{"name":"%s","categoryId":%d,"genreIds":[%d],"cookMinutes":%s,"spicy":false,"mainType":"MEAT",
				 "ingredients":%s,"steps":"切る\\n焼く","memo":"子どもに好評","recipeUrl":"%s"}"""
				.formatted(name, categories.findByName("主菜").orElseThrow().getId(),
						genres.findByName("和食").orElseThrow().getId(), minutes, ingredients, url);
	}

	private ResultActions sendJson(MockHttpServletRequestBuilder request, String json) throws Exception {
		return mvc.perform(withCsrf(request).session(hanako).contentType(MediaType.APPLICATION_JSON).content(json));
	}

	private long create(String ingredients) throws Exception {
		String body = sendJson(post("/api/dishes"), json("うちの炒め物", "12", ingredients, "https://example.com/r/1"))
				.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
		return JsonPath.<Integer>read(body, "$.id");
	}

	@Test
	void 共通の料理の材料と作り方を見られる() throws Exception {
		mvc.perform(get("/api/dishes/" + commonDishId).session(hanako)).andExpect(status().isOk())
				.andExpect(jsonPath("$.ingredients[0].name").value("豚こま切れ肉"))
				.andExpect(jsonPath("$.ingredients[0].amount").value("400g"))
				.andExpect(jsonPath("$.steps").isNotEmpty())
				.andExpect(jsonPath("$.mine").value(false));
	}

	@Test
	void 家族の人数分の量で見られる_編集用には4人分のまま出す() throws Exception {
		sendJson(put("/api/me/settings"), "{\"familySize\":3,\"noSpicy\":false,\"adventurousPerWeek\":1}")
				.andExpect(status().isOk()).andExpect(jsonPath("$.familySize").value(3));
		mvc.perform(get("/api/dishes/" + commonDishId + "?forFamily=true").session(hanako))
				.andExpect(jsonPath("$.ingredients[0].amount").value("300g"));
		mvc.perform(get("/api/dishes/" + commonDishId).session(hanako))
				.andExpect(jsonPath("$.ingredients[0].amount").value("400g"));
	}

	@Test
	void 登録した料理が詳細と一覧に出る() throws Exception {
		long id = create("[{\"name\":\"豚こま切れ肉\",\"amount\":\"200g\"},{\"name\":\"\",\"amount\":\"\"}]");
		mvc.perform(get("/api/dishes/" + id).session(hanako)).andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("うちの炒め物"))
				.andExpect(jsonPath("$.ingredients", hasSize(1)))
				.andExpect(jsonPath("$.steps").value("切る\n焼く"))
				.andExpect(jsonPath("$.memo").value("子どもに好評"))
				.andExpect(jsonPath("$.recipeUrl").value("https://example.com/r/1"))
				.andExpect(jsonPath("$.genres[0].name").value("和食"))
				.andExpect(jsonPath("$.mine").value(true));
		mvc.perform(get("/api/dishes").session(hanako)).andExpect(jsonPath("$[*].name", hasItem("うちの炒め物")));
	}

	@Test
	void 同じ材料を2行書いても1つにまとめる() throws Exception {
		long id = create("[{\"name\":\"卵\",\"amount\":\"2個\"},{\"name\":\" 卵 \",\"amount\":\"1個\"}]");
		mvc.perform(get("/api/dishes/" + id).session(hanako)).andExpect(jsonPath("$.ingredients", hasSize(1)))
				.andExpect(jsonPath("$.ingredients[0].amount").value("2個＋1個"));
	}

	@Test
	void 入力に不備があると登録できない() throws Exception {
		sendJson(post("/api/dishes"), json(" ", "12", "[]", "")).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("料理名を入力してください"));
		sendJson(post("/api/dishes"), json("料理", "0", "[]", "")).andExpect(status().isBadRequest());
		sendJson(post("/api/dishes"), json("料理", "null", "[]", "")).andExpect(status().isBadRequest());
		sendJson(post("/api/dishes"), json("料理", "\"abc\"", "[]", "")).andExpect(status().isBadRequest());
		sendJson(post("/api/dishes"), json("料理", "10", "[]", "javascript:alert(1)")).andExpect(status().isBadRequest());
	}

	@Test
	void 自分の料理を編集できる() throws Exception {
		long id = create("[{\"name\":\"卵\",\"amount\":\"2個\"},{\"name\":\"にら\",\"amount\":\"1束\"}]");
		sendJson(put("/api/dishes/" + id), json("にら玉", "8", "[{\"name\":\"卵\",\"amount\":\"3個\"}]", ""))
				.andExpect(status().isOk()).andExpect(jsonPath("$.name").value("にら玉"))
				.andExpect(jsonPath("$.ingredients", hasSize(1)))
				.andExpect(jsonPath("$.ingredients[0].amount").value("3個"))
				.andExpect(jsonPath("$.recipeUrl").doesNotExist());
	}

	@Test
	void 自分の料理を削除できる() throws Exception {
		long id = create("[{\"name\":\"卵\",\"amount\":\"2個\"}]");
		mvc.perform(withCsrf(delete("/api/dishes/" + id)).session(hanako)).andExpect(status().isNoContent());
		mvc.perform(get("/api/dishes/" + id).session(hanako)).andExpect(status().isNotFound());
		mvc.perform(get("/api/dishes").session(hanako)).andExpect(jsonPath("$[*].name", not(hasItem("うちの炒め物"))));
	}

	@Test
	void 共通の料理は編集も削除もできない() throws Exception {
		mvc.perform(withCsrf(delete("/api/dishes/" + commonDishId)).session(hanako)).andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").isNotEmpty());
		sendJson(put("/api/dishes/" + commonDishId), json("変更", "10", "[]", "")).andExpect(status().isForbidden());
	}

	@Test
	void 他の家庭の料理は無いものとして扱う() throws Exception {
		long id = create("[]");
		MockHttpSession taro = signup("taro");
		mvc.perform(get("/api/dishes/" + id).session(taro)).andExpect(status().isNotFound());
		mvc.perform(withCsrf(delete("/api/dishes/" + id)).session(taro)).andExpect(status().isNotFound());
		mvc.perform(withCsrf(put("/api/dishes/" + id)).session(taro).contentType(MediaType.APPLICATION_JSON)
				.content(json("乗っ取り", "10", "[]", ""))).andExpect(status().isNotFound());
	}

	@Test
	void 材料の代用品が一緒に返る() throws Exception {
		mvc.perform(get("/api/dishes/" + commonDishId).session(hanako))
				.andExpect(jsonPath("$.ingredients[?(@.name=='みりん')].substitutes[0].name").isNotEmpty())
				.andExpect(jsonPath("$.ingredients[?(@.name=='みりん')].substitutes[0].note").isNotEmpty())
				.andExpect(jsonPath("$.tip").isNotEmpty());
	}

	@Test
	void 代用品の無い材料は空の一覧になる() throws Exception {
		long id = create("[{\"name\":\"うちだけの材料\",\"amount\":\"1個\"}]");
		mvc.perform(get("/api/dishes/" + id).session(hanako))
				.andExpect(jsonPath("$.ingredients[0].substitutes", hasSize(0)));
	}

	@Test
	void 共通の料理の材料にはすべて代用の案内がある() {
		var guided = substitutes.findAll().stream().map(s -> s.getIngredient().getName()).toList();
		assertThat(dishes.findAll().stream()
				.flatMap(d -> d.getIngredients().stream()).map(line -> line.getIngredient().getName()).distinct())
				.isSubsetOf(guided);
	}

	@Test
	void 共通の料理は113品ですべてにコツがある() {
		assertThat(dishes.findAll()).hasSize(113)
				.allSatisfy(d -> assertThat(d.getTip()).as(d.getName()).isNotBlank());
	}

	@Test
	void 共通の料理にはすべて作り方がある() {
		assertThat(dishes.findAll())
				.allSatisfy(d -> assertThat(d.getSteps()).as(d.getName()).contains("\n"));
	}

	@Test
	void 共通の料理の材料はファイルに合わせて起動時に直る() throws Exception {
		Dish dish = dishes.findById(commonDishId).orElseThrow();
		List<String> expected = lines(dish);
		dish.getIngredients().removeFirst();
		dishes.saveAndFlush(dish);

		loader.run(null);
		assertThat(lines(dishes.findById(commonDishId).orElseThrow())).isEqualTo(expected);
	}

	private static List<String> lines(Dish dish) {
		return dish.getIngredients().stream()
				.map(line -> line.getIngredient().getName() + line.getAmount()).toList();
	}
}
