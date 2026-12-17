package com.example.kondate.controller;

import com.example.kondate.dto.GenreResponse;
import com.example.kondate.repository.GenreRepository;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 料理のジャンルの一覧。 */
@RestController
@RequestMapping("/api/genres")
public class GenreController {

	private final GenreRepository genres;

	public GenreController(GenreRepository genres) {
		this.genres = genres;
	}

	@GetMapping
	public List<GenreResponse> list() {
		return genres.findAllByOrderById().stream().map(GenreResponse::from).toList();
	}
}
