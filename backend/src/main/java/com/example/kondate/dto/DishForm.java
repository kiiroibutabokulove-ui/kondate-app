package com.example.kondate.dto;

import com.example.kondate.entity.MainType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

/** 料理の登録と編集で、画面から受け取る内容。 */
public record DishForm(
		@NotBlank(message = "料理名を入力してください")
		@Size(max = 50, message = "料理名は50文字以内にしてください")
		String name,

		@NotNull(message = "種類を選んでください")
		Long categoryId,

		List<Long> genreIds,

		@NotNull(message = "調理時間を入力してください")
		@Min(value = 1, message = "調理時間は1分以上にしてください")
		@Max(value = 600, message = "調理時間は600分以内にしてください")
		Integer cookMinutes,

		boolean spicy,

		MainType mainType,

		@Size(max = 50, message = "材料は50行以内にしてください")
		List<@Valid @NotNull IngredientLine> ingredients,

		@Size(max = 2000, message = "作り方は2000文字以内にしてください")
		String steps,

		@Size(max = 500, message = "メモは500文字以内にしてください")
		String memo,

		@Size(max = 500, message = "URLは500文字以内にしてください")
		@Pattern(regexp = "\\s*(https?://\\S+)?\\s*", message = "URLは http:// か https:// で始めてください")
		String recipeUrl) {

	/** 材料1行分。 */
	public record IngredientLine(
			@Size(max = 50, message = "材料名は50文字以内にしてください") String name,
			@Size(max = 30, message = "分量は30文字以内にしてください") String amount) {
	}
}
