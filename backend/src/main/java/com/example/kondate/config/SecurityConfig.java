package com.example.kondate.config;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

/** だれがどのAPIを使えるかを決める。 */
@Configuration
public class SecurityConfig {

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http, SecurityContextRepository contexts) throws Exception {
		return http
				.authorizeHttpRequests(auth -> auth
						.requestMatchers("/api/csrf", "/api/signup", "/api/login", "/error").permitAll()
						.anyRequest().authenticated())
				// トークンをクッキーで配り、ReactがヘッダーX-XSRF-TOKENに入れて送り返す
				.csrf(CsrfConfigurer::spa)
				.securityContext(context -> context.securityContextRepository(contexts))
				.exceptionHandling(errors -> errors
						.authenticationEntryPoint((request, response, e) ->
								writeError(response, HttpStatus.UNAUTHORIZED, "ログインしてください"))
						.accessDeniedHandler((request, response, e) ->
								writeError(response, HttpStatus.FORBIDDEN, "この操作はできません。画面を読み込み直してください")))
				// ログインとログアウトは AuthController で作るので、標準の画面は使わない
				.formLogin(AbstractHttpConfigurer::disable)
				.httpBasic(AbstractHttpConfigurer::disable)
				.logout(AbstractHttpConfigurer::disable)
				.build();
	}

	/** ログイン状態をセッションに保存する部品。 */
	@Bean
	SecurityContextRepository securityContextRepository() {
		return new HttpSessionSecurityContextRepository();
	}

	@Bean
	AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
		return configuration.getAuthenticationManager();
	}

	private static void writeError(HttpServletResponse response, HttpStatus status, String message) throws IOException {
		response.setStatus(status.value());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.setCharacterEncoding(StandardCharsets.UTF_8.name());
		response.getWriter().write("{\"message\":\"" + message + "\"}");
	}
}
