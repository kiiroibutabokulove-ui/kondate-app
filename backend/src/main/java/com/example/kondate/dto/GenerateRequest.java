package com.example.kondate.dto;

import jakarta.validation.constraints.Size;
import java.util.List;

/** おまかせで作る時に送る、使いたい食材。 */
public record GenerateRequest(
		@Size(max = 5, message = "使いたい食材は5つまでにしてください")
		List<@Size(max = 50, message = "食材の名前は50文字以内にしてください") String> ingredients) {
}
