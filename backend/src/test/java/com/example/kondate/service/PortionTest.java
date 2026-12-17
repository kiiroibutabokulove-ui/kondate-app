package com.example.kondate.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** 4人分のレシピを、人数分に直す計算。 */
class PortionTest {

	@ParameterizedTest
	@CsvSource({
			"4, 400g, 400g",
			"3, 400g, 300g",
			"3, 150g, 115g",
			"2, 1個, 1/2個",
			"2, 1/4個, 1/8個",
			"1, 1/4個, 1/8個",
			"3, 1/2個, 1/3個",
			"5, 1個, 1と1/4個",
			"8, 1と1/2本, 3本",
			"2, 大さじ1, 小さじ1と1/2",
			"3, 大さじ2, 大さじ1と1/2",
			"3, 大さじ1, 小さじ2と1/4",
			"2, 小さじ1/2, 小さじ1/4",
			"6, 大さじ2, 大さじ3",
			"3, 4杯分, 3杯分",
			"2, 少々, 少々",
			"2, 1/2個＋少々, 1/4個＋少々",
			"2, 大1本くらい, 大1本くらい（4人分）",
			"10, 5g, 13g",
			"3, 5個, 4個",
			"3, 30枚, 23枚",
			"3, 3缶, 2と1/2缶",
			"5, 大さじ5, 大さじ6と1/2",
	})
	void 分量を人数分にする(int familySize, String amount, String expected) {
		assertThat(new Portion(familySize).amount(amount)).isEqualTo(expected);
	}

	@ParameterizedTest
	@CsvSource({
			"3, 鍋に水1.2Lを入れ、4分煮る, 鍋に水900mlを入れ、4分煮る",
			"6, 水800mlを入れる, 水1.2Lを入れる",
			"2, 水50mlを加え170℃で2cmに切る, 水30mlを加え170℃で2cmに切る",
			"3, よくこね、4つに分けて焼く, よくこね、3つに分けて焼く",
			"5, 8つに分けて形を作る, 10個に分けて形を作る",
			"1, 4つに分けて形を作る, 1つにまとめて形を作る",
			"3, 鍋に水1.5L, 鍋に水1150ml",
			"2, 水大さじ4・だしの素, 水大さじ2・だしの素",
			"2, 卵2個を固くゆでる, 卵1個を固くゆでる",
			"4, 水200mlを入れる, 水200mlを入れる",
	})
	void 作り方の水の量や分ける数も直す(int familySize, String steps, String expected) {
		assertThat(new Portion(familySize).steps(steps)).isEqualTo(expected);
	}

	@Test
	void 分量や作り方が書かれていなくても困らない() {
		assertThat(new Portion(2).amount(null)).isNull();
		assertThat(new Portion(2).amount("")).isEmpty();
		assertThat(new Portion(2).steps(null)).isNull();
	}

	@Test
	void 買い物リストは合計してから人数分にする() {
		AmountTotal total = new AmountTotal(Map.of(), new Portion(3).scale());
		total.add("1/2個");
		total.add("1/2個");
		total.add("200g");
		assertThat(total).hasToString("3/4個＋150g");
	}
}
