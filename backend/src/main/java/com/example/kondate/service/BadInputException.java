package com.example.kondate.service;

/** 入力の内容に問題がある時に投げる。画面には400とメッセージが返る。 */
public class BadInputException extends RuntimeException {

	public BadInputException(String message) {
		super(message);
	}
}
