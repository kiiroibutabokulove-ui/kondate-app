package com.example.kondate.dto;

import com.example.kondate.entity.ShoppingMemo;

/** 買い物メモの1行。 */
public record MemoResponse(Long id, String name, boolean bought) {

	public static MemoResponse from(ShoppingMemo memo) {
		return new MemoResponse(memo.getId(), memo.getName(), memo.isBought());
	}
}
