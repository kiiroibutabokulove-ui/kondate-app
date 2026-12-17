package com.example.kondate.controller;

import com.example.kondate.dto.MessageResponse;
import com.example.kondate.service.BadInputException;
import com.example.kondate.service.ForbiddenException;
import com.example.kondate.service.NotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** 起きたエラーを、番号と日本語のメッセージに変えて返す。 */
@RestControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public MessageResponse handle(BadInputException e) {
		return new MessageResponse(e.getMessage());
	}

	@ExceptionHandler
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public MessageResponse handle(MethodArgumentNotValidException e) {
		return new MessageResponse(e.getBindingResult().getAllErrors().getFirst().getDefaultMessage());
	}

	@ExceptionHandler
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public MessageResponse handle(HttpMessageNotReadableException e) {
		return new MessageResponse("送られた内容の形が正しくありません");
	}

	@ExceptionHandler
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public MessageResponse handle(MethodArgumentTypeMismatchException e) {
		return new MessageResponse("指定した値の形が正しくありません");
	}

	@ExceptionHandler
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public MessageResponse handle(NotFoundException e) {
		return new MessageResponse(e.getMessage());
	}

	@ExceptionHandler
	@ResponseStatus(HttpStatus.FORBIDDEN)
	public MessageResponse handle(ForbiddenException e) {
		return new MessageResponse(e.getMessage());
	}

	@ExceptionHandler
	@ResponseStatus(HttpStatus.UNAUTHORIZED)
	public MessageResponse handle(AuthenticationException e) {
		return new MessageResponse("ユーザー名かパスワードが違います");
	}
}
