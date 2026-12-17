package com.example.kondate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional // テストごとにデータを元へ戻す
class AuthApiTest {

	private static final String PASSWORD = "test-pass-123";

	@Autowired
	MockMvc mvc;

	@Autowired
	JdbcTemplate jdbc;

	private ResultActions send(String path, String username, String password, MockHttpSession session) throws Exception {
		String json = "{\"username\":\"%s\",\"password\":\"%s\"}".formatted(username, password);
		return mvc.perform(withCsrf(post(path)).session(session).contentType(MediaType.APPLICATION_JSON).content(json));
	}

	/** 画面と同じように、受け取ったトークンをクッキーとヘッダーの両方で送る。 */
	private MockHttpServletRequestBuilder withCsrf(MockHttpServletRequestBuilder request) throws Exception {
		Cookie token = mvc.perform(get("/api/csrf")).andReturn().getResponse().getCookie("XSRF-TOKEN");
		return request.cookie(token).header("X-XSRF-TOKEN", token.getValue());
	}

	@Test
	void 未ログインでは利用者情報を見られない() throws Exception {
		mvc.perform(get("/api/me")).andExpect(status().isUnauthorized()).andExpect(jsonPath("$.message").isNotEmpty());
	}

	@Test
	void 登録するとそのままログイン状態になる() throws Exception {
		var session = new MockHttpSession();
		send("/api/signup", "hanako", PASSWORD, session).andExpect(status().isCreated());
		mvc.perform(get("/api/me").session(session))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.username").value("hanako"))
				.andExpect(jsonPath("$.noSpicy").value(false))
				.andExpect(jsonPath("$.password").doesNotExist());
	}

	@Test
	void 大文字や前後の空白が違うだけの名前は重複になる() throws Exception {
		send("/api/signup", "hanako", PASSWORD, new MockHttpSession()).andExpect(status().isCreated());
		send("/api/signup", " Hanako ", PASSWORD, new MockHttpSession())
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("このユーザー名は既に使われています"));
	}

	@Test
	void 入力に不備があると登録できない() throws Exception {
		send("/api/signup", "", PASSWORD, new MockHttpSession()).andExpect(status().isBadRequest());
		send("/api/signup", "hanako", "short", new MockHttpSession()).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").isNotEmpty());
		send("/api/signup", "hanako", "あ".repeat(30), new MockHttpSession()).andExpect(status().isBadRequest());
	}

	@Test
	void 正しいパスワードだけログインできる() throws Exception {
		send("/api/signup", "hanako", PASSWORD, new MockHttpSession());
		send("/api/login", "hanako", "wrong-pass", new MockHttpSession()).andExpect(status().isUnauthorized());
		send("/api/login", "nobody", PASSWORD, new MockHttpSession()).andExpect(status().isUnauthorized());

		var session = new MockHttpSession();
		send("/api/login", " HANAKO ", PASSWORD, session).andExpect(status().isOk());
		mvc.perform(get("/api/me").session(session)).andExpect(status().isOk());
	}

	@Test
	void ログアウトすると使えなくなる() throws Exception {
		var session = new MockHttpSession();
		send("/api/signup", "hanako", PASSWORD, session);
		mvc.perform(withCsrf(post("/api/logout")).session(session)).andExpect(status().isOk());
		assertThat(session.isInvalid()).isTrue();
	}

	@Test
	void CSRFトークンが無い登録は断る() throws Exception {
		mvc.perform(get("/api/csrf")).andExpect(status().isOk()).andExpect(cookie().exists("XSRF-TOKEN"));
		mvc.perform(post("/api/signup").contentType(MediaType.APPLICATION_JSON)
				.content("{\"username\":\"hanako\",\"password\":\"test-pass-123\"}")).andExpect(status().isForbidden());
	}

	@Test
	void パスワードはハッシュにして保存する() throws Exception {
		send("/api/signup", "hanako", PASSWORD, new MockHttpSession());
		String saved = jdbc.queryForObject("select password from users where username = 'hanako'", String.class);
		assertThat(saved).startsWith("$2").doesNotContain(PASSWORD);
	}
}
