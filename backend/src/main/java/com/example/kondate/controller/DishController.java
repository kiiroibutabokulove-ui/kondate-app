package com.example.kondate.controller;

import com.example.kondate.dto.DishSummary;
import com.example.kondate.service.DishService;
import com.example.kondate.service.UserService;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 料理の一覧・絞り込み。 */
@RestController
@RequestMapping("/api/dishes")
public class DishController {

	private final DishService dishService;
	private final UserService userService;

	public DishController(DishService dishService, UserService userService) {
		this.dishService = dishService;
		this.userService = userService;
	}

	@GetMapping
	public List<DishSummary> list(@RequestParam(required = false) Long category,
			@RequestParam(required = false) Long genre, @RequestParam(required = false) Integer maxMinutes,
			@RequestParam(required = false) Boolean spicy, @RequestParam(required = false) String ingredient,
			Authentication authentication) {
		return dishService.search(userService.current(authentication), category, genre, maxMinutes, spicy, ingredient);
	}
}
