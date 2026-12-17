package com.example.kondate;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.kondate.entity.Category;
import com.example.kondate.entity.Dish;
import com.example.kondate.entity.Genre;
import com.example.kondate.entity.Ingredient;
import com.example.kondate.entity.MainType;
import com.example.kondate.service.MenuPlanner;
import com.example.kondate.service.MenuPlanner.Conditions;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.function.ToDoubleFunction;
import java.util.stream.Stream;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

/** おまかせの選び方。くじ引きが入るので、大事な決まりは何度も繰り返して確かめる。 */
class MenuPlannerTest {

	static final Conditions FREE = new Conditions(false, null, 0, List.of());

	final Category main = new Category("主菜");
	final Category side = new Category("副菜");
	final Category soup = new Category("汁物");
	final List<Dish> dishes = new ArrayList<>();
	final Dish[][] week = new Dish[MenuPlanner.DAYS][3];
	ToDoubleFunction<List<Dish>> imbalance = meal -> 0;
	List<String> unused;

	Dish add(Category category, String name, int minutes, boolean spicy) {
		Dish dish = new Dish(null, category, name, minutes, spicy);
		dishes.add(dish);
		return dish;
	}

	Dish addMain(String name, MainType type) {
		Dish dish = add(main, name, 10, false);
		dish.setMainType(type);
		return dish;
	}

	/** 各種類に n 品ずつ入れる。主菜は肉と魚を半分ずつ。 */
	void addMany(int n) {
		for (int i = 0; i < n; i++) {
			addMain("主菜" + i, i % 2 == 0 ? MainType.MEAT : MainType.FISH);
			add(side, "副菜" + i, 10, false);
			add(soup, "汁物" + i, 10, false);
		}
	}

	void fill(Conditions conditions, String... wanted) {
		fillFrom(0, conditions, wanted);
	}

	void fillFrom(int firstDay, Conditions conditions, String... wanted) {
		unused = new MenuPlanner(dishes, List.of(main, side, soup), conditions, imbalance, week, new Random())
				.fill(firstDay, List.of(wanted));
	}

	Stream<Dish> all() {
		return Arrays.stream(week).flatMap(Arrays::stream);
	}

	@RepeatedTest(20)
	void 副菜と汁物はバランスの良くなるものから選ぶ() {
		addMany(30);
		// 番号が大きい料理ほど、バランスが悪いことにする
		imbalance = meal -> meal.stream().filter(dish -> dish.getCategory() != main)
				.mapToInt(dish -> Integer.parseInt(dish.getName().substring(2))).sum();
		fill(FREE);
		assertThat(Arrays.stream(week).flatMap(day -> Stream.of(day[1], day[2])))
				.allMatch(dish -> Integer.parseInt(dish.getName().substring(2)) < 20);
	}

	@RepeatedTest(20)
	void 料理が足りれば21の欄が全部ちがう料理で埋まる() {
		addMany(8);
		fill(FREE);
		assertThat(all()).hasSize(21).doesNotContainNull().doesNotHaveDuplicates();
		assertThat(Arrays.asList(week)).allSatisfy(day -> {
			assertThat(day[0].getCategory()).isSameAs(main);
			assertThat(day[1].getCategory()).isSameAs(side);
			assertThat(day[2].getCategory()).isSameAs(soup);
		});
	}

	@Test
	void 料理が足りなければ繰り返して埋める() {
		addMany(2);
		fill(FREE);
		assertThat(all()).doesNotContainNull();
		// 1品だけにかたよらず、3回と4回に分かれる
		assertThat(all().filter(dishes.get(0)::equals).count()).isBetween(3L, 4L);
	}

	@Test
	void 合う料理が1つも無い欄は空になる() {
		add(main, "激辛", 10, true);
		fill(new Conditions(true, null, 0, List.of()));
		assertThat(all()).containsOnlyNulls();
	}

	@RepeatedTest(20)
	void 辛いものNGなら辛い料理を入れない() {
		addMany(3);
		add(main, "激辛", 10, true).addIngredient(new Ingredient("唐辛子"), "1本");
		fill(new Conditions(true, null, 2, List.of()), "唐辛子");
		assertThat(all()).noneMatch(Dish::isSpicy);
		assertThat(unused).containsExactly("唐辛子");
	}

	@RepeatedTest(20)
	void 苦手な食材の料理は使いたい食材に書いても入れない() {
		addMany(3);
		add(main, "煮物", 10, false).addIngredient(new Ingredient("にんじん"), "1本");
		fill(new Conditions(false, null, 2, List.of("人参")), "にんじん");
		assertThat(all()).doesNotContainNull().noneMatch(dish -> dish.getName().equals("煮物"));
		assertThat(unused).containsExactly("にんじん");
	}

	@RepeatedTest(20)
	void 時間の上限は平日だけに効く() {
		addMany(5);
		for (int i = 0; i < 20; i++) {
			add(main, "長い" + i, 60, false).addIngredient(new Ingredient("牛すじ"), "1本");
		}
		fill(new Conditions(false, 30, 0, List.of()), "牛すじ");
		assertThat(Arrays.stream(week).limit(5).flatMap(Arrays::stream)).allMatch(d -> d.getCookMinutes() <= 30);
		assertThat(week[5][0].getCookMinutes()).isEqualTo(60);
	}

	@RepeatedTest(20)
	void 肉どうし魚どうしが続かない() {
		addMany(8);
		fill(FREE);
		for (int day = 1; day < MenuPlanner.DAYS; day++) {
			assertThat(week[day][0].getMainType()).isNotEqualTo(week[day - 1][0].getMainType());
		}
	}

	@RepeatedTest(20)
	void 使いたい食材の料理が入る() {
		addMany(20);
		add(side, "キャベツの副菜", 10, false).addIngredient(new Ingredient("キャベツ"), "1/4個");
		add(soup, "豚の汁物", 10, false).addIngredient(new Ingredient("豚こま切れ肉"), "100g");
		fill(FREE, "キャベツ", "豚", "ドリアン");
		assertThat(all().map(Dish::getName)).contains("キャベツの副菜", "豚の汁物");
		assertThat(unused).containsExactly("ドリアン");
	}

	@RepeatedTest(20)
	void 変わり種は決めた数だけ入り土日が先() {
		addMany(8);
		for (int i = 0; i < 5; i++) {
			addMain("変わり種" + i, MainType.OTHER).setTaste("めずらしい味");
		}
		fill(new Conditions(false, null, 2, List.of()));
		assertThat(all().filter(Dish::isAdventurous)).hasSize(2);
		assertThat(week[5][0].isAdventurous()).isTrue();
		assertThat(week[6][0].isAdventurous()).isTrue();
	}

	@RepeatedTest(20)
	void 変わり種を0にすると使いたい食材でも入れない() {
		addMany(8);
		Dish dish = addMain("変わり種", MainType.OTHER);
		dish.setTaste("めずらしい味");
		dish.addIngredient(new Ingredient("サフラン"), "少々");
		fill(FREE, "サフラン");
		assertThat(all()).noneMatch(Dish::isAdventurous);
		assertThat(unused).containsExactly("サフラン");
	}

	@RepeatedTest(20)
	void 副菜と汁物は主菜と雰囲気をそろえる() {
		for (int i = 0; i < 7; i++) {
			addMain("和の主菜" + i, MainType.OTHER).addGenre(new Genre("和食"));
			add(soup, "和の汁物" + i, 10, false).addGenre(new Genre("和食"));
			add(soup, "洋の汁物" + i, 10, false).addGenre(new Genre("イタリアン"));
		}
		fill(FREE);
		assertThat(Arrays.asList(week)).allMatch(day -> day[2].getName().startsWith("和"));
	}

	@RepeatedTest(20)
	void 途中の日から作ると前の日は変えず同じ料理も出さない() {
		addMany(8);
		week[0][0] = dishes.get(0);
		week[2][0] = dishes.get(3);
		fillFrom(3, FREE);
		assertThat(week[0][0]).isSameAs(dishes.get(0));
		assertThat(week[1]).containsOnlyNulls();
		assertThat(Arrays.stream(week).skip(3).flatMap(Arrays::stream)).doesNotContainNull()
				.doesNotContain(dishes.get(0), dishes.get(3));
	}
}
