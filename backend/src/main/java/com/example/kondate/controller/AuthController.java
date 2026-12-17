package com.example.kondate.controller;

import com.example.kondate.dto.LoginRequest;
import com.example.kondate.dto.MeResponse;
import com.example.kondate.dto.MessageResponse;
import com.example.kondate.dto.SignupRequest;
import com.example.kondate.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** 新規登録・ログイン・ログアウト。 */
@RestController
@RequestMapping("/api")
public class AuthController {

	private final UserService userService;
	private final AuthenticationManager authenticationManager;
	private final SecurityContextRepository contexts;

	public AuthController(UserService userService, AuthenticationManager authenticationManager,
			SecurityContextRepository contexts) {
		this.userService = userService;
		this.authenticationManager = authenticationManager;
		this.contexts = contexts;
	}

	@GetMapping("/csrf")
	public MessageResponse csrf(CsrfToken token) {
		token.getToken(); // 読み出した時に、クッキーが発行される
		return new MessageResponse("ok");
	}

	@PostMapping("/signup")
	@ResponseStatus(HttpStatus.CREATED)
	public MeResponse signup(@Valid @RequestBody SignupRequest form, HttpServletRequest request,
			HttpServletResponse response) {
		userService.signup(form.username(), form.password());
		return login(form.username(), form.password(), request, response);
	}

	@PostMapping("/login")
	public MeResponse login(@Valid @RequestBody LoginRequest form, HttpServletRequest request,
			HttpServletResponse response) {
		return login(form.username(), form.password(), request, response);
	}

	@PostMapping("/logout")
	public MessageResponse logout(Authentication authentication, HttpServletRequest request,
			HttpServletResponse response) {
		new SecurityContextLogoutHandler().logout(request, response, authentication);
		return new MessageResponse("ログアウトしました");
	}

	private MeResponse login(String username, String password, HttpServletRequest request,
			HttpServletResponse response) {
		// 名前とパスワードを確かめる。間違っていれば例外になり、401が返る
		Authentication authentication = authenticationManager
				.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(username, password));

		// ログインの前後でセッションIDを変え、IDを盗まれても使えないようにする
		request.getSession();
		request.changeSessionId();

		var context = SecurityContextHolder.createEmptyContext();
		context.setAuthentication(authentication);
		SecurityContextHolder.setContext(context);
		contexts.saveContext(context, request, response);
		return MeResponse.from(userService.current(authentication));
	}
}
