package com.example.kondate.controller;

import com.example.kondate.dto.ChangeItemRequest;
import com.example.kondate.dto.GenerateRequest;
import com.example.kondate.dto.PlanResponse;
import com.example.kondate.service.PlanService;
import com.example.kondate.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 1週間の献立。week は this（今週）か next（来週）。 */
@RestController
@RequestMapping("/api/plans")
public class PlanController {

	private final PlanService planService;
	private final UserService userService;

	public PlanController(PlanService planService, UserService userService) {
		this.planService = planService;
		this.userService = userService;
	}

	@GetMapping
	public PlanResponse find(@RequestParam(defaultValue = "this") String week, Authentication authentication) {
		return planService.find(userService.current(authentication), week);
	}

	@PostMapping("/generate")
	public PlanResponse generate(@RequestParam(defaultValue = "this") String week,
			@Valid @RequestBody GenerateRequest request, Authentication authentication) {
		return planService.generate(userService.current(authentication), week, request.ingredients());
	}

	@PutMapping("/items/{id}")
	public PlanResponse change(@PathVariable Long id, @RequestBody ChangeItemRequest request,
			Authentication authentication) {
		return planService.change(userService.current(authentication), id, request.dishId());
	}

	@PostMapping("/items/{id}/random")
	public PlanResponse changeAtRandom(@PathVariable Long id, Authentication authentication) {
		return planService.changeAtRandom(userService.current(authentication), id);
	}
}
