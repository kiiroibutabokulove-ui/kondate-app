package com.example.kondate.service;

import com.example.kondate.entity.Category;
import com.example.kondate.entity.Dish;
import com.example.kondate.entity.Genre;
import com.example.kondate.entity.MainType;
import com.example.kondate.entity.User;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * おまかせ献立の選び方。1週間分（7日 × 主菜・副菜・汁物）の欄を、次の順に埋める。
 * <ol>
 * <li>使いたい食材の入った料理（早い日から）</li>
 * <li>変わり種（時間のある土日を先に）</li>
 * <li>残りの主菜（肉や魚が続かないように）</li>
 * <li>残りの副菜と汁物（主菜と、和風・洋風・アジア風をそろえる）</li>
 * </ol>
 * 副菜と汁物は、その日の3品を合わせた栄養のバランスが良くなるものから選ぶ。
 * データベースは使わないので、この部品だけでテストできる。
 */
public class MenuPlanner {

	public static final int DAYS = 7;
	private static final int SATURDAY = 5;

	/** バランスの良い順に並べた時、上から何割を候補に残すか。1位だけにすると、毎週同じ料理になってしまう。 */
	private static final double BALANCED_RATE = 0.3;

	/** 一緒に食べて合うジャンルの組。 */
	private static final Map<String, String> STYLES = Map.of(
			"和食", "和風",
			"洋食", "洋風", "イタリアン", "洋風", "フレンチ", "洋風",
			"中華", "アジア風", "韓国風", "アジア風", "エスニック", "アジア風");

	/** 家族の条件。weekdayMaxMinutes が null なら上限なし。 */
	public record Conditions(boolean noSpicy, Integer weekdayMaxMinutes, int adventurousPerWeek,
			List<String> dislikedIngredients) {

		public static Conditions of(User user) {
			return new Conditions(user.isNoSpicy(), user.getWeekdayMaxMinutes(), user.getAdventurousPerWeek(),
					user.getDislikedIngredients());
		}
	}

	private final List<Dish> candidates;
	private final List<Category> categories;
	private final Conditions conditions;
	private final ToDoubleFunction<List<Dish>> imbalance;
	private final Random random;

	/** [日][種類] の表。空の欄は null。 */
	private final Dish[][] week;

	/**
	 * @param categories 主菜・副菜・汁物の順
	 * @param imbalance  1日分の料理を渡すと、栄養のバランスの悪さを返す（0 が最も良い）
	 * @param week       先に決まっている料理の表。残すもの以外は null にしておく
	 */
	public MenuPlanner(List<Dish> candidates, List<Category> categories, Conditions conditions,
			ToDoubleFunction<List<Dish>> imbalance, Dish[][] week, Random random) {
		this.candidates = candidates.stream()
				.filter(dish -> !IngredientWords.uses(dish, conditions.dislikedIngredients()))
				.collect(Collectors.toCollection(ArrayList::new));
		Collections.shuffle(this.candidates, random); // 先頭から選べば、毎回ちがう献立になる
		this.categories = categories;
		this.conditions = conditions;
		this.imbalance = imbalance;
		this.week = week;
		this.random = random;
	}

	/**
	 * firstDay（0＝月曜）から日曜までの空いた欄を埋める。
	 *
	 * @return 使いたい食材のうち、入れられなかったもの
	 */
	public List<String> fill(int firstDay, List<String> wantedIngredients) {
		List<String> unused = wantedIngredients.stream().filter(name -> !placeWanted(firstDay, name)).toList();
		placeAdventurous(firstDay);
		for (int column = 0; column < categories.size(); column++) {
			for (int day = firstDay; day < DAYS; day++) {
				if (week[day][column] == null) {
					week[day][column] = choose(day, column);
				}
			}
		}
		return unused;
	}

	/** 食材の入った料理を1品入れる。もう入っていれば何もしない。 */
	private boolean placeWanted(int firstDay, String ingredient) {
		Predicate<Dish> uses = dish -> IngredientWords.uses(dish, List.of(ingredient));
		if (IntStream.range(firstDay, DAYS).mapToObj(day -> week[day]).flatMap(Arrays::stream)
				.anyMatch(dish -> dish != null && uses.test(dish))) {
			return true;
		}
		List<Integer> days = IntStream.range(firstDay, DAYS).boxed().toList();
		return candidates.stream().filter(uses.and(Predicate.not(Dish::isAdventurous))).anyMatch(d -> place(d, days))
				|| canAddAdventurous() && candidates.stream().filter(uses.and(Dish::isAdventurous))
						.anyMatch(d -> place(d, days));
	}

	private void placeAdventurous(int firstDay) {
		List<Integer> weekend = shuffledDays(Math.max(firstDay, SATURDAY), DAYS);
		List<Integer> weekdays = shuffledDays(firstDay, SATURDAY);
		for (Dish dish : candidates) {
			if (!canAddAdventurous()) {
				return;
			}
			if (dish.isAdventurous() && !place(dish, daysWithoutAdventurous(weekend))) {
				place(dish, daysWithoutAdventurous(weekdays));
			}
		}
	}

	private List<Integer> shuffledDays(int from, int to) {
		List<Integer> days = IntStream.range(from, to).boxed().collect(Collectors.toCollection(ArrayList::new));
		Collections.shuffle(days, random);
		return days;
	}

	private List<Integer> daysWithoutAdventurous(List<Integer> days) {
		return days.stream()
				.filter(day -> Arrays.stream(week[day]).noneMatch(dish -> dish != null && dish.isAdventurous()))
				.toList();
	}

	private boolean canAddAdventurous() {
		return usedDishes().stream().filter(Dish::isAdventurous).count() < conditions.adventurousPerWeek();
	}

	/** days のうち、最初に空いている日へ入れる。 */
	private boolean place(Dish dish, List<Integer> days) {
		int column = columnOf(dish);
		if (usedDishes().contains(dish)) {
			return false;
		}
		for (int day : days) {
			if (week[day][column] == null && fits(dish, day)) {
				week[day][column] = dish;
				return true;
			}
		}
		return false;
	}

	/** 1つの欄に入れる料理を選ぶ。条件に合う料理が1つも無ければ null。 */
	public Dish choose(int day, int column) {
		List<Dish> choices = candidates.stream()
				.filter(dish -> columnOf(dish) == column && fits(dish, day))
				.filter(dish -> !dish.isAdventurous() || canAddAdventurous())
				.toList();
		// 同じ週に同じ料理は出さない。足りない時だけ、出した回数の少ないものをもう一度出す
		long fewest = choices.stream().mapToLong(this::countUsed).min().orElse(0);
		choices = prefer(choices, dish -> countUsed(dish) == fewest);
		choices = prefer(choices, column == 0 ? dish -> isDifferentTypeFromNeighbors(dish, day)
				: dish -> matchesStyle(dish, week[day][0]));
		// 主菜は絞らない。絞ると、唐揚げのような料理がほとんど出なくなる
		if (column > 0) {
			choices = wellBalanced(choices, day, column);
		}
		return choices.isEmpty() ? null : choices.get(0);
	}

	/** 好みに合うものがあればそれだけに絞り、無ければ元のまま返す。 */
	private static List<Dish> prefer(List<Dish> choices, Predicate<Dish> preference) {
		List<Dish> preferred = choices.stream().filter(preference).toList();
		return preferred.isEmpty() ? choices : preferred;
	}

	/** その日のほかの料理と合わせて、バランスの良くなるものだけを残す。順番は変えない。 */
	private List<Dish> wellBalanced(List<Dish> choices, int day, int column) {
		if (choices.isEmpty()) {
			return choices;
		}
		Map<Dish, Double> scores = new HashMap<>();
		for (Dish dish : choices) {
			List<Dish> meal = new ArrayList<>(List.of(dish));
			for (int other = 0; other < week[day].length; other++) {
				if (other != column && week[day][other] != null) {
					meal.add(week[day][other]);
				}
			}
			scores.put(dish, imbalance.applyAsDouble(meal));
		}
		int rank = (int) Math.ceil(choices.size() * BALANCED_RATE);
		double limit = scores.values().stream().sorted().skip(rank - 1).findFirst().orElseThrow();
		return choices.stream().filter(dish -> scores.get(dish) <= limit).toList();
	}

	/** 家族の条件に合うか。平日だけ、調理時間の上限を見る。 */
	private boolean fits(Dish dish, int day) {
		if (conditions.noSpicy() && dish.isSpicy()) {
			return false;
		}
		Integer max = conditions.weekdayMaxMinutes();
		return day >= SATURDAY || max == null || dish.getCookMinutes() <= max;
	}

	/** 前の日と次の日の主菜が、同じ肉どうし・魚どうしにならないか。 */
	private boolean isDifferentTypeFromNeighbors(Dish dish, int day) {
		MainType type = dish.getMainType();
		return type == null || type == MainType.OTHER
				|| !hasMainType(day - 1, type) && !hasMainType(day + 1, type);
	}

	private boolean hasMainType(int day, MainType type) {
		return day >= 0 && day < DAYS && week[day][0] != null && week[day][0].getMainType() == type;
	}

	/** 主菜と雰囲気が合うか。ジャンルの無い料理は、何にでも合うとみなす。 */
	private static boolean matchesStyle(Dish dish, Dish main) {
		if (main == null) {
			return true;
		}
		Set<String> mainStyles = stylesOf(main);
		Set<String> styles = stylesOf(dish);
		return mainStyles.isEmpty() || styles.isEmpty() || !Collections.disjoint(mainStyles, styles);
	}

	private static Set<String> stylesOf(Dish dish) {
		return dish.getGenres().stream().map(Genre::getName).filter(STYLES::containsKey).map(STYLES::get)
				.collect(Collectors.toSet());
	}

	private long countUsed(Dish dish) {
		return usedDishes().stream().filter(dish::equals).count();
	}

	private Collection<Dish> usedDishes() {
		return Arrays.stream(week).flatMap(Arrays::stream).filter(dish -> dish != null).toList();
	}

	private int columnOf(Dish dish) {
		return categories.indexOf(dish.getCategory());
	}
}
