package com.example.kondate.dto;

import com.example.kondate.entity.User;

/** 画面へ返す利用者情報。パスワードは入れない。 */
public record MeResponse(String username, int familySize, boolean noSpicy, Integer weekdayMaxMinutes,
		int adventurousPerWeek) {

	public static MeResponse from(User user) {
		return new MeResponse(user.getUsername(), user.getFamilySize(), user.isNoSpicy(), user.getWeekdayMaxMinutes(),
				user.getAdventurousPerWeek());
	}
}
