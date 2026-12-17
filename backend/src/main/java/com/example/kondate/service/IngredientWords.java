package com.example.kondate.service;

import com.example.kondate.entity.Dish;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** 利用者が書いた食材の言葉（「人参」「牛肉」など）が、どの材料を指すかを決める。 */
final class IngredientWords {

	/** 書き方がちがうだけの、同じ食材。カタカナとひらがなのちがいは、書かなくても同じとみなす。 */
	private static final List<Set<String>> SAME = List.of(
			Set.of("人参", "にんじん"), Set.of("玉葱", "玉ねぎ", "たまねぎ"), Set.of("茄子", "なす"),
			Set.of("胡瓜", "きゅうり"), Set.of("南瓜", "かぼちゃ"), Set.of("大蒜", "にんにく"),
			Set.of("生姜", "しょうが"), Set.of("牛蒡", "ごぼう"), Set.of("韮", "にら"), Set.of("筍", "たけのこ"),
			Set.of("椎茸", "しいたけ"), Set.of("馬鈴薯", "じゃがいも", "じゃが芋"), Set.of("さつま芋", "さつまいも"),
			Set.of("胡麻", "ごま"), Set.of("海老", "えび"), Set.of("鯖", "さば"), Set.of("鱈", "たら"),
			Set.of("鰤", "ぶり"), Set.of("鮭", "さけ", "しゃけ", "さーもん"), Set.of("浅利", "あさり"),
			Set.of("卵", "玉子", "たまご"), Set.of("若布", "わかめ"), Set.of("鹿尾菜", "ひじき"),
			Set.of("豆腐", "とうふ"), Set.of("納豆", "なっとう"), Set.of("香草", "ぱくちー", "こりあんだー"));

	/** まとめた呼び方と、その中身。そのまま探すと、ちがう物（牛乳や玉ねぎ）まで当たる言葉も入れる。 */
	private static final Map<String, List<String>> GROUPS = Map.ofEntries(
			Map.entry("きのこ", List.of("しめじ", "えのき", "まっしゅるーむ", "しいたけ", "椎茸", "まいたけ", "えりんぎ", "なめこ", "きのこ")),
			Map.entry("ねぎ", List.of("長ねぎ", "青ねぎ", "小ねぎ", "万能ねぎ", "白ねぎ")),
			Map.entry("葱", List.of("長ねぎ", "青ねぎ", "小ねぎ", "万能ねぎ", "白ねぎ")),
			Map.entry("牛", List.of("牛こま", "牛もも", "牛ばら", "牛すじ", "牛ひき", "牛肉", "合いびき", "こんびーふ")),
			Map.entry("牛肉", List.of("牛こま", "牛もも", "牛ばら", "牛すじ", "牛ひき", "牛肉", "合いびき", "こんびーふ")),
			Map.entry("豚肉", List.of("豚", "合いびき")),
			Map.entry("鶏", List.of("鶏もも", "鶏むね", "鶏ひき", "鶏ささみ", "鶏手羽", "鶏肉", "焼き鳥")),
			Map.entry("鶏肉", List.of("鶏もも", "鶏むね", "鶏ひき", "鶏ささみ", "鶏手羽", "鶏肉", "焼き鳥")),
			Map.entry("もも", List.of("もも缶", "白桃", "黄桃")));

	private IngredientWords() {
	}

	/** 前後の空白を取り、空の行と重なりを除く。 */
	static List<String> clean(List<String> words) {
		return words == null ? List.of() : words.stream().filter(Objects::nonNull).map(String::strip)
				.filter(word -> !word.isEmpty()).distinct().toList();
	}

	static boolean matches(String word, String ingredientName) {
		String name = toHiragana(ingredientName);
		return expand(toHiragana(word.strip())).stream().anyMatch(name::contains);
	}

	/** 言葉のどれかに当たる材料を、料理が使っているか。 */
	static boolean uses(Dish dish, Collection<String> words) {
		return dish.getIngredients().stream().map(line -> line.getIngredient().getName())
				.anyMatch(name -> words.stream().anyMatch(word -> matches(word, name)));
	}

	private static Collection<String> expand(String word) {
		List<String> group = GROUPS.get(word);
		if (group != null) {
			return group;
		}
		Set<String> words = new LinkedHashSet<>(List.of(word));
		SAME.stream().filter(same -> same.contains(word)).forEach(words::addAll);
		return words;
	}

	private static String toHiragana(String text) {
		StringBuilder result = new StringBuilder();
		for (char c : text.toCharArray()) {
			result.append(c >= 'ァ' && c <= 'ヶ' ? (char) (c - 'ァ' + 'ぁ') : c);
		}
		return result.toString();
	}
}
