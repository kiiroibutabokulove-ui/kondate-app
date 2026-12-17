package com.example.kondate.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SignupRequest(
		@NotBlank(message = "ユーザー名を入力してください")
		@Pattern(regexp = "\\s*([A-Za-z0-9_]{3,20})?\\s*", message = "ユーザー名は半角英数字と _ で3〜20文字にしてください")
		String username,

		@NotBlank(message = "パスワードを入力してください")
		@Size(min = 8, max = 64, message = "パスワードは8〜64文字にしてください")
		@Pattern(regexp = "[\\x20-\\x7E]*", message = "パスワードは半角の英数字と記号にしてください")
		String password) {
}
