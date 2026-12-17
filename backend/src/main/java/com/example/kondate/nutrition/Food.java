package com.example.kondate.nutrition;

import java.text.Normalizer;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 食材1つの栄養と、「1個」や「大さじ1」が何 g か。どの売り場にあるか。
 *
 * @param per100g     食べる部分 100g あたりの栄養
 * @param staple      主食になる物（ごはん・麺など）か
 * @param edibleRate  g で書かれた時の、食べられる割合（殻つきのあさりは 0.4）
 * @param spoonGrams  大さじ1の重さ。スプーンで量らない物は null
 * @param unitGrams   「個」「本」などの1つ分の重さ。「適量」「少々」も入る
 * @param shop        売り場。買わない物（水）は空
 */
public record Food(Nutrition per100g, boolean staple, double edibleRate, Double spoonGrams,
		Map<String, Double> unitGrams, String shop) {

	private static final double SPOON_ML = 15;
	private static final double CUP_ML = 200;

	private static final String NUMBER = "(\\d+と\\d+/\\d+|\\d+/\\d+|\\d+(?:\\.\\d+)?)";
	private static final Pattern SPOON = Pattern.compile("(大さじ|小さじ)" + NUMBER);
	private static final Pattern COUNT = Pattern.compile(NUMBER + "(\\D+)");

	/** 「1/2個」「大さじ1と1/2」「300g」のような分量を g に直す。分からない時は空。 */
	public OptionalDouble toGrams(String amount) {
		if (amount == null || amount.isBlank()) {
			return OptionalDouble.empty();
		}
		double total = 0;
		// 全角の数字や空白をそろえる。「2個＋1個」は別々に直して足す
		for (String part : Normalizer.normalize(amount, Normalizer.Form.NFKC).replaceAll("\\s|約", "").split("\\+")) {
			Double grams = partToGrams(part);
			if (grams == null) {
				return OptionalDouble.empty();
			}
			total += grams;
		}
		return OptionalDouble.of(total);
	}

	private Double partToGrams(String part) {
		if (unitGrams.containsKey(part)) { // 適量・少々
			return unitGrams.get(part);
		}
		Matcher spoon = SPOON.matcher(part);
		if (spoon.matches()) {
			double ml = spoon.group(1).equals("大さじ") ? SPOON_ML : 5;
			return mlToGrams(ml * parse(spoon.group(2)));
		}
		Matcher count = COUNT.matcher(part);
		if (!count.matches()) {
			return null;
		}
		double number = parse(count.group(1));
		String unit = count.group(2).replaceFirst("分$", ""); // 「4杯分」は「4杯」と同じ
		return switch (unit) {
			case "g", "グラム" -> number * edibleRate;
			case "kg", "キロ" -> number * 1000 * edibleRate;
			case "ml", "mL", "cc" -> mlToGrams(number);
			case "L", "l" -> mlToGrams(number * 1000);
			case "カップ" -> mlToGrams(number * CUP_ML);
			default -> unitGrams.containsKey(unit) ? number * unitGrams.get(unit) : null;
		};
	}

	private Double mlToGrams(double ml) {
		return spoonGrams == null ? null : ml / SPOON_ML * spoonGrams;
	}

	/** 「2」「0.5」「1/2」「1と1/2」を数にする。0で割る分数は 0 とみなす。 */
	private static double parse(String number) {
		double total = 0;
		for (String part : number.split("と")) {
			String[] fraction = part.split("/");
			double denominator = fraction.length == 2 ? Double.parseDouble(fraction[1]) : 1;
			total += denominator == 0 ? 0 : Double.parseDouble(fraction[0]) / denominator;
		}
		return total;
	}
}
