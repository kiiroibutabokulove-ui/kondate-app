package com.example.kondate.dto;

import java.util.List;

/**
 * 1週間分の買い物リスト。
 *
 * @param planned  その週の献立があるか
 * @param sections 売り場ごとの材料。店を回る順に並ぶ
 */
public record ShoppingList(boolean planned, List<Section> sections) {

	public record Section(String shop, List<Item> items) {
	}

	/**
	 * @param amount       買う量の合計。前に買った分（partlyBought の時）は除く
	 * @param dishNames    使う料理
	 * @param bought       全部買ったか
	 * @param partlyBought 一部の料理の分だけ買ってあるか（買ったあとで献立を変えた時）
	 */
	public record Item(Long ingredientId, String name, String amount, List<String> dishNames, boolean bought,
			boolean partlyBought) {
	}
}
