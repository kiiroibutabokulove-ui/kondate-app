package com.example.kondate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.lessThanOrEqualTo;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.kondate.entity.Category;
import com.example.kondate.entity.Dish;
import com.example.kondate.entity.Ingredient;
import com.example.kondate.repository.CategoryRepository;
import com.example.kondate.repository.DishRepository;
import com.example.kondate.repository.GenreRepository;
import com.example.kondate.repository.IngredientRepository;
import com.example.kondate.repository.UserRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.ResultActions;

class DishListTest extends ApiTestSupport {

	@Autowired
	UserRepository users;
	@Autowired
	CategoryRepository categories;
	@Autowired
	DishRepository dishes;
	@Autowired
	GenreRepository genres;
	@Autowired
	IngredientRepository ingredients;

	MockHttpSession hanako;
	Category main;

	@BeforeEach
	void 花子と太郎の料理を1品ずつ用意する() throws Exception {
		hanako = signup("hanako");
		signup("taro");
		main = categories.findByName("主菜").orElseThrow();
		Ingredient ingredient = ingredients.save(new Ingredient("テスト100%みそ"));

		Dish hanakosDish = new Dish(users.findByUsername("hanako").orElseThrow(), main, "花子の激辛なべ", 45, true);
		hanakosDish.addIngredient(ingredient, "大さじ1");
		dishes.save(hanakosDish);
		dishes.save(new Dish(users.findByUsername("taro").orElseThrow(), main, "太郎のひみつ丼", 10, false));
		dishes.flush();
	}

	private ResultActions list(String query) throws Exception {
		return mvc.perform(get("/api/dishes" + query).session(hanako));
	}

	@Test
	void 共通の料理と自分の料理だけが出る() throws Exception {
		list("").andExpect(status().isOk())
				.andExpect(jsonPath("$[*].name", hasItem("豚の生姜焼き")))
				.andExpect(jsonPath("$[*].name", hasItem("花子の激辛なべ")))
				.andExpect(jsonPath("$[*].name", not(hasItem("太郎のひみつ丼"))))
				.andExpect(jsonPath("$[?(@.name=='花子の激辛なべ')].mine").value(true))
				.andExpect(jsonPath("$[?(@.name=='豚の生姜焼き')].mine").value(false));
	}

	@Test
	void 種類で絞り込める() throws Exception {
		list("?category=" + main.getId())
				.andExpect(jsonPath("$[*].categoryName", everyItem(is("主菜"))))
				.andExpect(jsonPath("$[*].name", hasItem("花子の激辛なべ")));
	}

	@Test
	void ジャンルで絞り込め1つの料理が複数のジャンルに出る() throws Exception {
		list("?genre=" + genres.findByName("丼・ごはん").orElseThrow().getId())
				.andExpect(jsonPath("$[*].name", hasItem("親子丼")))
				.andExpect(jsonPath("$[*].name", not(hasItem("豚の生姜焼き"))));
		list("?genre=" + genres.findByName("和食").orElseThrow().getId())
				.andExpect(jsonPath("$[*].name", hasItem("親子丼")))
				.andExpect(jsonPath("$[?(@.name=='親子丼')].genres[*]", is(List.of("和食", "丼・ごはん"))));
		list("?genre=" + genres.findByName("麺").orElseThrow().getId())
				.andExpect(jsonPath("$[*].name", hasItem("焼きうどん")));
	}

	@Test
	void すべてのジャンルに共通の料理がある() throws Exception {
		for (var genre : genres.findAll()) {
			list("?genre=" + genre.getId()).andExpect(jsonPath("$").isNotEmpty());
		}
	}

	@Test
	void 変わり種だけに絞り込め味の説明が付く() throws Exception {
		list("?adventurous=true").andExpect(jsonPath("$[*].name", hasItem("ビビンバ")))
				.andExpect(jsonPath("$[*].name", not(hasItem("肉じゃが"))))
				.andExpect(jsonPath("$[*].taste", everyItem(is(not(""))))).andExpect(jsonPath("$.length()").value(18));
	}

	@Test
	void 時短は15分以内の料理に付く() throws Exception {
		list("").andExpect(jsonPath("$[?(@.quick==true)].cookMinutes", everyItem(lessThanOrEqualTo(15))))
				.andExpect(jsonPath("$[?(@.quick==false)].cookMinutes", everyItem(greaterThan(15))));
	}

	@Test
	void 時間は上限ちょうどまで出る() throws Exception {
		list("?maxMinutes=45").andExpect(jsonPath("$[*].name", hasItem("花子の激辛なべ")));
		list("?maxMinutes=44").andExpect(jsonPath("$[*].name", not(hasItem("花子の激辛なべ"))))
				.andExpect(jsonPath("$[*].cookMinutes", everyItem(lessThanOrEqualTo(44))));
	}

	@Test
	void 辛さで絞り込める() throws Exception {
		list("?spicy=false").andExpect(jsonPath("$[*].spicy", everyItem(is(false))));
		list("?spicy=true").andExpect(jsonPath("$[*].spicy", everyItem(is(true))))
				.andExpect(jsonPath("$[*].name", hasItem("花子の激辛なべ")));
	}

	@Test
	void 材料名の一部で絞り込める() throws Exception {
		mvc.perform(get("/api/dishes").param("ingredient", "100%みそ").session(hanako))
				.andExpect(jsonPath("$.length()").value(1));
		// 「%」は何にでも合う記号ではなく、ただの文字として探す
		mvc.perform(get("/api/dishes").param("ingredient", "テ%そ").session(hanako))
				.andExpect(jsonPath("$.length()").value(0));
	}

	@Test
	void 条件は組み合わせられ空の条件は無視する() throws Exception {
		list("?category=" + main.getId() + "&maxMinutes=45&spicy=true&ingredient=みそ")
				.andExpect(jsonPath("$[*].name", hasItem("花子の激辛なべ")));
		list("?category=&genre=&maxMinutes=&spicy=&ingredient=").andExpect(status().isOk())
				.andExpect(jsonPath("$[*].name", hasItem("花子の激辛なべ")));
	}

	@Test
	void 条件の形が変なら400を返す() throws Exception {
		list("?maxMinutes=abc").andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").isNotEmpty());
		list("?maxMinutes=0").andExpect(status().isBadRequest());
	}

	@Test
	void 種類は主菜と副菜と汁物の順に出る() throws Exception {
		mvc.perform(get("/api/categories").session(hanako)).andExpect(status().isOk())
				.andExpect(jsonPath("$[*].name", is(List.of("主菜", "副菜", "汁物"))));
	}

	@Test
	void 厳しい条件でも1週間分の共通の料理がある() {
		for (Category category : categories.findAll()) {
			List<Dish> common = dishes.findAll().stream()
					.filter(d -> d.getUser() == null && d.getCategory().equals(category) && !d.isSpicy()).toList();
			assertThat(common).as(category.getName() + "（30分以内）").filteredOn(d -> d.getCookMinutes() <= 30)
					.hasSizeGreaterThanOrEqualTo(7);
			assertThat(common).as(category.getName() + "（15分以内）").filteredOn(d -> d.getCookMinutes() <= 15)
					.hasSizeGreaterThanOrEqualTo(4);
			assertThat(common).allSatisfy(d -> assertThat(d.getIngredients()).isNotEmpty());
		}
	}
}
