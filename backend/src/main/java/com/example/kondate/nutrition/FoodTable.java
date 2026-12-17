package com.example.kondate.nutrition;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

/**
 * 食材の栄養・重さ・売り場の表。
 * 元は resources の nutrition.csv（文部科学省「日本食品標準成分表（八訂）」を加工して作成。売り場は自分で付けた）。
 * 利用者が書きかえる物ではないので、データベースには入れず、起動した時に1回だけ読む。
 */
@Component
public class FoodTable {

	/** 成分表の番号の頭2けたが 06 なら野菜。 */
	private static final String VEGETABLE_PREFIX = "06";

	private final Map<String, Food> foods = new HashMap<>();

	public FoodTable() throws IOException {
		new ClassPathResource("nutrition.csv").getContentAsString(StandardCharsets.UTF_8).lines().skip(1)
				.map(line -> line.split(",", -1)).forEach(this::addFood);
	}

	/** 名前か別名で探す。表に無い時は null。 */
	public Food find(String name) {
		return foods.get(name);
	}

	/** 1行＝「食材;別名,番号,食品名,kcal,たんぱく質,脂質,炭水化物,食塩,主食,食べられる割合,大さじ1のg,単位=g;単位=g,売り場」 */
	private void addFood(String[] cells) {
		double[] n = new double[5];
		for (int i = 0; i < n.length; i++) {
			n[i] = Double.parseDouble(cells[3 + i]);
		}
		Map<String, Double> units = new HashMap<>();
		for (String unit : cells[11].split(";")) {
			if (!unit.isEmpty()) {
				String[] nameAndGrams = unit.split("=");
				units.put(nameAndGrams[0], Double.valueOf(nameAndGrams[1]));
			}
		}
		double vegetable = cells[1].startsWith(VEGETABLE_PREFIX) ? 100 : 0;
		Food food = new Food(new Nutrition(n[0], n[1], n[2], n[3], n[4], vegetable), cells[8].equals("○"),
				Double.parseDouble(cells[9]), cells[10].isEmpty() ? null : Double.valueOf(cells[10]), units,
				cells[12]);
		for (String name : cells[0].split(";")) {
			foods.put(name, food);
		}
	}
}
