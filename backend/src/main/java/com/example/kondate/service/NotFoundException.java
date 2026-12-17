package com.example.kondate.service;

/** 探しているデータが無い時に投げる。画面には404が返る。 */
public class NotFoundException extends RuntimeException {

	public NotFoundException(String message) {
		super(message);
	}
}
