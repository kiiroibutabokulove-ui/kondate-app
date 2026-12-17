package com.example.kondate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import com.example.kondate.entity.Category;
import com.example.kondate.entity.Dish;
import com.example.kondate.entity.Ingredient;
import com.example.kondate.nutrition.Balance;
import com.example.kondate.nutrition.Balance.Level;
import com.example.kondate.nutrition.Nutrition;
import com.example.kondate.nutrition.FoodTable;
import com.example.kondate.nutrition.NutritionCalculator;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.core.io.ClassPathResource;

class NutritionTest {

	private final NutritionCalculator calculator = new NutritionCalculator(new FoodTable());

	NutritionTest() throws IOException {
	}

	private static Dish dish(String... namesAndAmounts) {
		Dish dish = new Dish(null, new Category("主菜"), "テスト", 10, false);
		for (int i = 0; i < namesAndAmounts.length; i += 2) {
			dish.addIngredient(new Ingredient(namesAndAmounts[i]), namesAndAmounts[i + 1]);
		}
		return dish;
	}

	/** 4人分の分量を書いて、1人分の kcal を確かめる。 */
	@ParameterizedTest
	@CsvSource({
			"鶏もも肉, 400g, 190", // 100g で 190kcal
			"鶏もも肉, ４００ｇ, 190",
			"鶏もも肉, 約 0.4 kg, 190",
			"卵, 4個, 71", // 1個50g
			"卵, 2個＋2個, 71",
			"玉ねぎ, 1/2個, 7.8",
			"サラダ油, 大さじ1と1/2, 39.9",
			"サラダ油, 小さじ3, 26.6",
			"牛乳, 400ml, 63",
			"小麦粉, 1カップ, 104.7",
			"ごはん, 4杯分, 234",
			"あさり, 200g, 5.8", // 殻の重さを除く
			"揚げ油, 適量, 88.6",
	})
	void 分量をグラムに直して1人分を出す(String name, String amount, double kcal) {
		assertThat(calculator.calculate(dish(name, amount)).nutrition().kcal()).isCloseTo(kcal, within(0.1));
	}

	@Test
	void 分からない材料や分量があれば計算しない() {
		var result = calculator.calculate(dish("鶏もも肉", "2枚", "ふしぎな実", "1個", "しょうゆ", "お好みで", "卵", ""));
		assertThat(result.nutrition()).isNull();
		assertThat(result.unknownIngredients()).containsExactly("ふしぎな実", "しょうゆ", "卵");
		assertThat(calculator.calculate(dish()).nutrition()).isNull();
	}

	@Test
	void 最初から入っている料理はすべて計算できる() throws IOException {
		List<String[]> lines = new ClassPathResource("initial-dishes.csv").getContentAsString(StandardCharsets.UTF_8)
				.lines().skip(1).map(line -> line.split(",", -1)).toList();
		assertThat(lines).isNotEmpty().allSatisfy(cells -> {
			var result = calculator.calculate(dish(cells[6].split("[:;]")));
			assertThat(result.unknownIngredients()).as(cells[1]).isEmpty();
			assertThat(result.nutrition().kcal()).as(cells[1]).isBetween(5.0, 1100.0);
		});
	}

	@Test
	void 主食が無い日はごはん1杯を足す() {
		Dish egg = dish("卵", "4個");
		Dish noodles = dish("うどん", "4玉");
		var withRice = calculator.calculateMeal(List.of(egg));
		assertThat(withRice.riceAdded()).isTrue();
		assertThat(withRice.nutrition().kcal()).isCloseTo(71 + 234, within(0.1));
		var withNoodles = calculator.calculateMeal(List.of(egg, noodles));
		assertThat(withNoodles.riceAdded()).isFalse();
		assertThat(withNoodles.nutrition().kcal()).isCloseTo(71 + 190, within(0.1));
		assertThat(calculator.calculateMeal(List.of(egg, dish())).nutrition()).isNull();
	}

	@Test
	void 野菜の重さは野菜だけを数える() {
		Nutrition n = calculator.calculate(dish("キャベツ", "400g", "じゃがいも", "400g", "しめじ", "1袋")).nutrition();
		assertThat(n.vegetable()).isCloseTo(100, within(0.01));
	}

	@Test
	void 目標の範囲に入っているかを見分ける() {
		// たんぱく質 15%・脂質 25%・炭水化物 60%
		Nutrition good = new Nutrition(600, 22.5, 150 / 9.0, 90, 0, 0);
		Balance balance = Balance.of(good);
		assertThat(balance.protein()).isEqualTo(new Balance.Share(15, Level.GOOD));
		assertThat(balance.fat()).isEqualTo(new Balance.Share(25, Level.GOOD));
		assertThat(balance.carbohydrate()).isEqualTo(new Balance.Share(60, Level.GOOD));
		assertThat(Balance.distance(good)).isZero();

		Nutrition fatty = new Nutrition(600, 15, 40, 45, 0, 0);
		assertThat(Balance.of(fatty).protein().level()).isEqualTo(Level.LOW);
		assertThat(Balance.of(fatty).fat().level()).isEqualTo(Level.HIGH);
		assertThat(Balance.of(fatty).carbohydrate().level()).isEqualTo(Level.LOW);
		assertThat(Balance.distance(fatty)).isPositive();
	}
}
