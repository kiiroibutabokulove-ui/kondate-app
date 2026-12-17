package com.example.kondate.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class IngredientWordsTest {

	@ParameterizedTest
	@CsvSource({
			"人参, にんじん, true", "ニンジン, にんじん, true", "にんじん, 人参, true",
			"トマト, ミニトマト, true", "とまと, カットトマト缶, true",
			"きのこ, しめじ, true", "キノコ, マッシュルーム, true",
			"ねぎ, 長ねぎ, true", "ネギ, 玉ねぎ, false", "玉葱, 玉ねぎ, true",
			"牛肉, 牛こま切れ肉, true", "牛肉, 合いびき肉, true", "牛, 牛乳, false", "牛乳, 牛乳, true",
			"豚肉, 豚ひき肉, true", "鶏肉, 鶏むね肉, true", "鶏, 鶏がらスープの素, false",
			"さけ, 生鮭, true", "さけ, 酒, false", "サーモン, 塩鮭, true", "もも, 鶏もも肉, false",
			"エビ, えび, true", "玉子, 卵, true", "パクチー, パクチー, true",
	})
	void 書き方がちがっても同じ食材だと分かる(String word, String ingredient, boolean expected) {
		assertThat(IngredientWords.matches(word, ingredient)).isEqualTo(expected);
	}
}
