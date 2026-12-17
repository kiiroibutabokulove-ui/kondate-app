package com.example.kondate.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** 家族の条件。weekdayMaxMinutes が null なら上限なし。 */
public record SettingsForm(
		boolean noSpicy,

		@Min(value = 1, message = "平日の調理時間は1分以上にしてください")
		@Max(value = 600, message = "平日の調理時間は600分以内にしてください")
		Integer weekdayMaxMinutes,

		@NotNull(message = "変わり種の数を選んでください")
		@Min(value = 0, message = "変わり種は週0〜2品で選んでください")
		@Max(value = 2, message = "変わり種は週0〜2品で選んでください")
		Integer adventurousPerWeek) {
}
