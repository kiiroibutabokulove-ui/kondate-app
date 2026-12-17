package com.example.kondate.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 買い物メモに足す物。「、」で区切ると、まとめて足せる。 */
public record MemoRequest(
		@NotBlank(message = "買う物を入力してください")
		@Size(max = 200, message = "一度に足せるのは200文字までです")
		String names) {
}
