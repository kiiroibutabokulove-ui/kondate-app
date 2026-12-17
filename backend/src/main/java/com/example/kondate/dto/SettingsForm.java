package com.example.kondate.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

/** 家族の条件。weekdayMaxMinutes が null なら上限なし。 */
public record SettingsForm(
		@NotNull(message = "家族の人数を選んでください")
		@Min(value = 1, message = "家族の人数は1〜10人で選んでください")
		@Max(value = 10, message = "家族の人数は1〜10人で選んでください")
		Integer familySize,

		boolean noSpicy,

		@Min(value = 1, message = "平日の調理時間は1分以上にしてください")
		@Max(value = 600, message = "平日の調理時間は600分以内にしてください")
		Integer weekdayMaxMinutes,

		@NotNull(message = "変わり種の数を選んでください")
		@Min(value = 0, message = "変わり種は週0〜2品で選んでください")
		@Max(value = 2, message = "変わり種は週0〜2品で選んでください")
		Integer adventurousPerWeek,

		@Size(max = 20, message = "苦手な食材は20個までにしてください")
		List<@Size(max = 50, message = "食材の名前は50文字以内にしてください") String> dislikedIngredients) {
}
