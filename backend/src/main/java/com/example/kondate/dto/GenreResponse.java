package com.example.kondate.dto;

import com.example.kondate.entity.Genre;

public record GenreResponse(Long id, String name) {

	public static GenreResponse from(Genre genre) {
		return new GenreResponse(genre.getId(), genre.getName());
	}
}
