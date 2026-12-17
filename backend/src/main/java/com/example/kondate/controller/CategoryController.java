package com.example.kondate.controller;

import com.example.kondate.dto.CategoryResponse;
import com.example.kondate.repository.CategoryRepository;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 料理の種類の一覧。 */
@RestController
@RequestMapping("/api/categories")
public class CategoryController {

	private final CategoryRepository categories;

	public CategoryController(CategoryRepository categories) {
		this.categories = categories;
	}

	@GetMapping
	public List<CategoryResponse> list() {
		return categories.findAllByOrderById().stream().map(CategoryResponse::from).toList();
	}
}
