package com.example.kondate.controller;

import com.example.kondate.dto.MeResponse;
import com.example.kondate.dto.SettingsForm;
import com.example.kondate.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** ログイン中の利用者の情報。 */
@RestController
@RequestMapping("/api/me")
public class MeController {

	private final UserService userService;

	public MeController(UserService userService) {
		this.userService = userService;
	}

	@GetMapping
	public MeResponse me(Authentication authentication) {
		return MeResponse.from(userService.current(authentication));
	}

	@PutMapping("/settings")
	public MeResponse changeSettings(@Valid @RequestBody SettingsForm form, Authentication authentication) {
		return MeResponse.from(userService.changeSettings(authentication, form));
	}
}
