package com.example.kondate.service;

/** 見ることはできても、変えられないデータを変えようとした時に投げる。画面には403が返る。 */
public class ForbiddenException extends RuntimeException {

	public ForbiddenException(String message) {
		super(message);
	}
}
