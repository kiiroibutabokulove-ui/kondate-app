package com.example.kondate.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AmountTotalTest {

	/** 左は「、」で区切った、料理ごとの分量。 */
	@ParameterizedTest
	@CsvSource({
			"1/2個、1個, 1と1/2個",
			"1/4個、1/4個, 1/2個",
			"1/3本、1/2本、1本, 1と5/6本",
			"300g、250g, 550g",
			"1個、100g, 1個＋100g",
			"1/4個、2枚, 1/4個＋2枚",
			"2個＋1個、３個, 6個",
			"1と1/2個、0.5個, 2個",
			"大さじ1、大さじ1/2, 大さじ1と1/2",
			"小さじ2、小さじ1, 大さじ1",
			"大さじ1、小さじ1, 大さじ1＋小さじ1",
			"小さじ1/2、小さじ1/2, 小さじ1",
			"大さじ1/2, 小さじ1と1/2",
			"1/8個、1/3個, 約1/2個",
			"少々、少々, 少々",
			"適量、少々, 適量＋少々",
			"大さじ2、少々, 大さじ2",
			"大さじ2、適量, 大さじ2＋適量",
			"ひとつかみ、1袋, 1袋＋ひとつかみ",
			"4杯分、4杯分, 8杯分",
			"大さじ12、小さじ2, 約大さじ13",
			"1/0個, 0個",
	})
	void 分量を足せる(String amounts, String expected) {
		AmountTotal total = new AmountTotal(Map.of());
		for (String amount : amounts.split("、")) {
			total.add(amount);
		}
		assertThat(total).hasToString(expected);
	}

	@Test
	void 分量が無ければ空になる() {
		AmountTotal total = new AmountTotal(Map.of());
		total.add(null);
		total.add(" ");
		assertThat(total.toString()).isEmpty();
	}

	@Test
	void 個と枚は重さが分かれば個にそろえる() {
		AmountTotal cabbage = new AmountTotal(Map.of("個", 1000.0, "枚", 50.0));
		cabbage.add("1/4個");
		cabbage.add("5枚");
		assertThat(cabbage).hasToString("1/2個");
		cabbage.add("1枚");
		assertThat(cabbage).hasToString("約3/4個");
	}
}
