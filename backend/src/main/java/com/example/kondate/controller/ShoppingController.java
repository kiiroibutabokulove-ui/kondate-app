package com.example.kondate.controller;

import com.example.kondate.dto.BoughtRequest;
import com.example.kondate.dto.ShoppingList;
import com.example.kondate.service.ShoppingService;
import com.example.kondate.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** 買い物リスト。week は this（今週）か next（来週）。 */
@RestController
@RequestMapping("/api/plans/shopping-list")
public class ShoppingController {

	private final ShoppingService shoppingService;
	private final UserService userService;

	public ShoppingController(ShoppingService shoppingService, UserService userService) {
		this.shoppingService = shoppingService;
		this.userService = userService;
	}

	@GetMapping
	public ShoppingList find(@RequestParam(defaultValue = "this") String week, Authentication authentication) {
		return shoppingService.find(userService.current(authentication), week);
	}

	@PutMapping("/{ingredientId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void check(@PathVariable Long ingredientId, @RequestParam(defaultValue = "this") String week,
			@RequestBody BoughtRequest request, Authentication authentication) {
		shoppingService.check(userService.current(authentication), week, ingredientId, request.bought());
	}
}
