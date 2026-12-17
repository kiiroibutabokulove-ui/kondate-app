package com.example.kondate.service;

import java.text.Normalizer;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 「1/2個」と「1個」を足して「1と1/2個」にするような、分量の合計。
 * 単位が同じ物だけを足す。「1個」と「100g」は足せないので「1個＋100g」と並べる。
 */
class AmountTotal {

	private static final String NUMBER = "(?:(\\d{1,6})と)?(\\d{1,6}(?:\\.\\d{1,3})?)(?:/(\\d{1,6}))?";
	private static final Pattern SPOON = Pattern.compile("(大さじ|小さじ)" + NUMBER);
	private static final String TEASPOON = "小さじ";
	private static final Pattern COUNT = Pattern.compile(NUMBER + "(\\D+)");
	private static final int TEASPOONS = 3; // 大さじ1＝小さじ3
	/** これより多い調味料は、小さじの端数を切り上げて読みやすくする。 */
	private static final int MANY_TABLESPOONS = 5;
	private static final double ERROR = 1e-6; // 1/3 などの、計算のわずかなずれ

	/** 人数に合わせた時に、量りやすい数へ丸める先。 */
	private static final double[] EASY_FRACTIONS = { 0, 1 / 4.0, 1 / 3.0, 1 / 2.0, 2 / 3.0, 3 / 4.0, 1 };

	private final Map<String, Double> unitGrams;
	private final double scale;
	private double teaspoons;
	private final Map<String, Double> counts = new LinkedHashMap<>();
	/** 「適量」や、数を読み取れなかった分量。 */
	private final Set<String> words = new LinkedHashSet<>();

	/** unitGrams は「個」や「枚」の1つ分の重さ。分からない材料は空。 */
	AmountTotal(Map<String, Double> unitGrams) {
		this(unitGrams, 1);
	}

	/** scale は合計に掛ける数。4人分のレシピを3人分にするなら 0.75。 */
	AmountTotal(Map<String, Double> unitGrams, double scale) {
		this.unitGrams = unitGrams;
		this.scale = scale;
	}

	boolean hasNumber() {
		return teaspoons > 0 || !counts.isEmpty();
	}

	void add(String amount) {
		if (amount == null || amount.isBlank()) {
			return;
		}
		// 全角の数字や空白をそろえる
		for (String part : Normalizer.normalize(amount, Normalizer.Form.NFKC).replaceAll("\\s|約", "").split("\\+")) {
			Matcher spoon = SPOON.matcher(part);
			Matcher count = COUNT.matcher(part);
			if (spoon.matches()) {
				teaspoons += parse(spoon, 2) * (spoon.group(1).equals("大さじ") ? TEASPOONS : 1);
			} else if (count.matches()) {
				counts.merge(count.group(4), parse(count, 1), Double::sum);
			} else if (!part.isEmpty()) {
				words.add(part);
			}
		}
	}

	/** 合計を読める形にする。分量が1つも無ければ空の文字。 */
	@Override
	public String toString() {
		Set<String> parts = new LinkedHashSet<>();
		leavesToWhole(counts).forEach((unit, total) -> parts.add(format(scaled(total, unit)) + unit));
		if (teaspoons > 0) {
			parts.add(formatSpoons());
		}
		if (parts.isEmpty()) {
			parts.addAll(words);
		} else { // 「大さじ3」に「少々」を足しても、買う量は変わらない
			words.stream().filter(word -> !word.equals("少々")).forEach(parts::add);
		}
		return String.join("＋", parts);
	}

	/** キャベツの「1/4個」と「5枚」のような時は、枚を個に直して足す。 */
	private Map<String, Double> leavesToWhole(Map<String, Double> source) {
		if (!source.keySet().containsAll(Set.of("個", "枚")) || !unitGrams.keySet().containsAll(Set.of("個", "枚"))) {
			return source;
		}
		Map<String, Double> result = new LinkedHashMap<>(source);
		result.merge("個", result.remove("枚") * unitGrams.get("枚") / unitGrams.get("個"), Double::sum);
		return result;
	}

	/** 「大さじ1と1/2」のように言えない時は「大さじ1＋小さじ1」にする。 */
	private String formatSpoons() {
		double teaspoons = scaled(this.teaspoons, TEASPOON);
		double tablespoons = teaspoons / TEASPOONS;
		if (isWhole(tablespoons) || tablespoons > 1 && isWhole(tablespoons * 2)) {
			return "大さじ" + format(tablespoons);
		}
		if (tablespoons > MANY_TABLESPOONS && scale != 1) { // 料理の味が変わらないよう、近い方にする
			return "大さじ" + format(Math.round(tablespoons * 2) / 2.0);
		}
		if (tablespoons > MANY_TABLESPOONS) {
			return "約大さじ" + (long) Math.ceil(tablespoons);
		}
		long whole = (long) Math.floor(tablespoons + ERROR);
		String rest = "小さじ" + format(teaspoons - whole * TEASPOONS);
		return whole == 0 ? rest : "大さじ" + whole + "＋" + rest;
	}

	/** 人数に合わせる。「3/8個」や「112.5g」のような、量りにくい数は近い数にする。 */
	private double scaled(double total, String unit) {
		double value = total * scale;
		if (scale == 1 || total == 0) {
			return value;
		}
		if (unit.equals("g") || unit.equals("ml")) {
			return value < 20 ? Math.max(1, Math.round(value)) : Math.round(value / 5) * 5;
		}
		if (value < 1 / 4.0) {
			return value < 3 / 16.0 ? 1 / 8.0 : 1 / 4.0;
		}
		if (!unit.equals(TEASPOON) && value >= 2) { // 卵の「3と3/4個」や、皮の「22と1/2枚」は使いにくい
			return value >= 10 ? Math.round(value) : Math.round(value * 2) / 2.0;
		}
		double whole = Math.floor(value + ERROR);
		double best = 0;
		for (double fraction : EASY_FRACTIONS) {
			if (Math.abs(value - whole - fraction) < Math.abs(value - whole - best) - ERROR) {
				best = fraction;
			}
		}
		return whole + best;
	}

	private static double parse(Matcher matcher, int group) {
		double whole = matcher.group(group) == null ? 0 : Double.parseDouble(matcher.group(group));
		double denominator = matcher.group(group + 2) == null ? 1 : Double.parseDouble(matcher.group(group + 2));
		return denominator == 0 ? whole : whole + Double.parseDouble(matcher.group(group + 1)) / denominator;
	}

	/** 1.5 → 「1と1/2」。きりの悪い分数は、足りなくならないよう 1/4 きざみに切り上げる。 */
	private static String format(double value) {
		for (int denominator : new int[] { 1, 2, 3, 4, 6, 8 }) {
			if (isWhole(value * denominator)) {
				return fraction(Math.round(value * denominator), denominator);
			}
		}
		long quarters = (long) Math.ceil(value * 4);
		return "約" + (quarters % 4 == 0 ? String.valueOf(quarters / 4)
				: quarters % 2 == 0 ? fraction(quarters / 2, 2) : fraction(quarters, 4));
	}

	private static String fraction(long numerator, int denominator) {
		long whole = numerator / denominator;
		long rest = numerator % denominator;
		if (rest == 0) {
			return String.valueOf(whole);
		}
		return (whole == 0 ? "" : whole + "と") + rest + "/" + denominator;
	}

	private static boolean isWhole(double value) {
		return Math.abs(value - Math.round(value)) < ERROR;
	}
}
