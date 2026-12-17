package com.example.kondate.nutrition;

/**
 * 栄養の量。重さは g、エネルギーは kcal。
 *
 * @param vegetable 野菜の重さ（いも・きのこ・海藻は含まない）
 */
public record Nutrition(double kcal, double protein, double fat, double carbohydrate, double salt, double vegetable) {

	public static final Nutrition ZERO = new Nutrition(0, 0, 0, 0, 0, 0);

	public Nutrition plus(Nutrition other) {
		return new Nutrition(kcal + other.kcal, protein + other.protein, fat + other.fat,
				carbohydrate + other.carbohydrate, salt + other.salt, vegetable + other.vegetable);
	}

	public Nutrition times(double rate) {
		return new Nutrition(kcal * rate, protein * rate, fat * rate, carbohydrate * rate, salt * rate,
				vegetable * rate);
	}
}
