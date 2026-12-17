package com.example.kondate.nutrition;

/**
 * たんぱく質・脂質・炭水化物（PFC）が、エネルギーの何％ずつかを表す。
 * 目標は「日本人の食事摂取基準（2025年版）」の1〜49歳の目標量。
 */
public record Balance(Share protein, Share fat, Share carbohydrate) {

	public enum Level {
		LOW, GOOD, HIGH
	}

	/** 1つの栄養素の割合（％）と、目標の範囲に入っているか。 */
	public record Share(int percent, Level level) {

		private static Share of(double percent, int min, int max) {
			// 画面に出す整数で判定する。「20％なのに多め」と見えないようにするため
			int rounded = (int) Math.round(percent);
			return new Share(rounded, rounded < min ? Level.LOW : rounded > max ? Level.HIGH : Level.GOOD);
		}
	}

	private static final int PROTEIN_MIN = 13;
	private static final int PROTEIN_MAX = 20;
	private static final int FAT_MIN = 20;
	private static final int FAT_MAX = 30;
	private static final int CARBOHYDRATE_MIN = 50;
	private static final int CARBOHYDRATE_MAX = 65;

	/** 1g あたり、たんぱく質4・脂質9・炭水化物4 kcal で計算する。 */
	public static Balance of(Nutrition n) {
		double[] percents = percents(n);
		return new Balance(Share.of(percents[0], PROTEIN_MIN, PROTEIN_MAX), Share.of(percents[1], FAT_MIN, FAT_MAX),
				Share.of(percents[2], CARBOHYDRATE_MIN, CARBOHYDRATE_MAX));
	}

	/** 目標の範囲から、合わせて何％はずれているか。0 なら全部ちょうどいい。 */
	public static double distance(Nutrition n) {
		double[] percents = percents(n);
		return outside(percents[0], PROTEIN_MIN, PROTEIN_MAX) + outside(percents[1], FAT_MIN, FAT_MAX)
				+ outside(percents[2], CARBOHYDRATE_MIN, CARBOHYDRATE_MAX);
	}

	private static double[] percents(Nutrition n) {
		double protein = n.protein() * 4;
		double fat = n.fat() * 9;
		double carbohydrate = n.carbohydrate() * 4;
		double total = protein + fat + carbohydrate;
		if (total == 0) {
			return new double[3];
		}
		return new double[] { protein / total * 100, fat / total * 100, carbohydrate / total * 100 };
	}

	private static double outside(double value, int min, int max) {
		return Math.max(0, Math.max(min - value, value - max));
	}
}
