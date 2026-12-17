package com.example.kondate.service;

import java.util.Map;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** 4人分で書いたレシピを、家族の人数分に直す。 */
class Portion {

	/** レシピは4人分で書く決まり。 */
	private static final int RECIPE_SERVINGS = 4;
	private static final Pattern DIGIT = Pattern.compile("[0-9０-９]");
	/** 作り方の文の中で、人数に合わせて変える所。「4分煮る」「2cm」「170℃」などは変えない。 */
	private static final Pattern LIQUID = Pattern.compile("(\\d+(?:\\.\\d+)?)(ml|L)");
	private static final Pattern SPOONS_OF_WATER = Pattern.compile("(?<=水)大さじ\\d+");
	private static final Pattern PIECES = Pattern.compile("(\\d+)つに分け");
	private static final Pattern EGGS = Pattern.compile("(?<=卵)\\d+個");

	private final double scale;

	Portion(int familySize) {
		this.scale = (double) familySize / RECIPE_SERVINGS;
	}

	double scale() {
		return scale;
	}

	/** 「400g」→3人なら「300g」。数を読み取れない時は、4人分のままだと書きそえる。 */
	String amount(String amount) {
		if (scale == 1 || amount == null || amount.isBlank()) {
			return amount;
		}
		return Stream.of(amount.split("[+＋]")).map(String::strip).filter(part -> !part.isEmpty()).map(part -> {
			AmountTotal total = new AmountTotal(Map.of(), scale);
			total.add(part);
			return total.hasNumber() || !DIGIT.matcher(part).find() ? total.toString() : part + "（4人分）";
		}).collect(Collectors.joining("＋"));
	}

	/** 作り方の中の、水の量や、分ける数を直す。 */
	String steps(String steps) {
		if (scale == 1 || steps == null) {
			return steps;
		}
		String result = LIQUID.matcher(steps).replaceAll(this::liquid);
		result = PIECES.matcher(result).replaceAll(this::pieces);
		result = SPOONS_OF_WATER.matcher(result).replaceAll(m -> amount(m.group()));
		return EGGS.matcher(result).replaceAll(m -> amount(m.group()));
	}

	/** 「4つに分け」→「3つに分け」。1つなら「1つにまとめ」、10から上は「10個に分け」。 */
	private String pieces(MatchResult match) {
		long count = Math.round(number(match) * scale);
		return count <= 1 ? "1つにまとめ" : count + (count < 10 ? "つ" : "個") + "に分け";
	}

	/** 量りやすいよう、10ml（500mlから上は50ml）きざみにする。きりのいい時だけ「1.2L」と書く。 */
	private String liquid(MatchResult match) {
		double milliliters = number(match) * (match.group(2).equals("L") ? 1000 : 1) * scale;
		int unit = milliliters < 500 ? 10 : 50;
		long rounded = Math.max(10, Math.round(milliliters / unit) * unit);
		if (rounded < 1000 || rounded % 100 != 0) {
			return rounded + "ml";
		}
		return rounded / 1000 + (rounded % 1000 == 0 ? "" : "." + rounded % 1000 / 100) + "L";
	}

	private static double number(MatchResult match) {
		return Double.parseDouble(match.group(1));
	}
}
