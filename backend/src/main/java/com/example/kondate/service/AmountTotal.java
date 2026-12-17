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
	private static final Pattern COUNT = Pattern.compile(NUMBER + "(\\D+)");
	private static final int TEASPOONS = 3; // 大さじ1＝小さじ3
	/** これより多い調味料は、小さじの端数を切り上げて読みやすくする。 */
	private static final int MANY_TABLESPOONS = 5;
	private static final double ERROR = 1e-6; // 1/3 などの、計算のわずかなずれ

	private final Map<String, Double> unitGrams;
	private double teaspoons;
	private final Map<String, Double> counts = new LinkedHashMap<>();
	/** 「適量」や、数を読み取れなかった分量。 */
	private final Set<String> words = new LinkedHashSet<>();

	/** unitGrams は「個」や「枚」の1つ分の重さ。分からない材料は空。 */
	AmountTotal(Map<String, Double> unitGrams) {
		this.unitGrams = unitGrams;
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
		leavesToWhole(counts).forEach((unit, total) -> parts.add(format(total) + unit));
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
		double tablespoons = teaspoons / TEASPOONS;
		if (isWhole(tablespoons) || tablespoons > 1 && isWhole(tablespoons * 2)) {
			return "大さじ" + format(tablespoons);
		}
		if (tablespoons > MANY_TABLESPOONS) {
			return "約大さじ" + (long) Math.ceil(tablespoons);
		}
		long whole = (long) Math.floor(tablespoons + ERROR);
		String rest = "小さじ" + format(teaspoons - whole * TEASPOONS);
		return whole == 0 ? rest : "大さじ" + whole + "＋" + rest;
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
