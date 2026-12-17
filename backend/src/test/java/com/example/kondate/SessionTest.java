package com.example.kondate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.servlet.http.Cookie;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;

/** ログインを30日覚える仕組みのテスト。クッキーだけで、ログインしたままになるか。 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, // クッキーの設定は、本物のサーバーを立てた時に読まれる
		properties = {"spring.autoconfigure.exclude=", "spring.datasource.url=jdbc:h2:mem:kondate-session-test"})
class SessionTest extends ApiTestSupport {

	@Autowired
	private JdbcTemplate jdbc;

	@Test
	void クッキーだけでログインが続き_ログアウトすると使えなくなる() throws Exception {
		Cookie login = send("/api/signup", "taro", PASSWORD, new MockHttpSession())
				.andExpect(status().isCreated()).andReturn().getResponse().getCookie("SESSION");

		assertThat(login.getMaxAge()).isEqualTo((int) Duration.ofDays(30).toSeconds());
		assertThat(login.isHttpOnly()).isTrue(); // 画面のプログラムからは読めない
		assertThat(login.getAttribute("SameSite")).isEqualToIgnoringCase("lax");
		assertThat(jdbc.queryForObject("select max_inactive_interval from spring_session", Integer.class))
				.isEqualTo((int) Duration.ofDays(30).toSeconds());
		mvc.perform(get("/api/me").cookie(login)).andExpect(status().isOk());

		mvc.perform(withCsrf(post("/api/logout")).cookie(login)).andExpect(status().isOk());
		mvc.perform(get("/api/me").cookie(login)).andExpect(status().isUnauthorized());
	}
}
