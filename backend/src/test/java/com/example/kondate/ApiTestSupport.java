package com.example.kondate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import jakarta.servlet.http.Cookie;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

/** APIのテストで共通に使う準備。 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional // テストごとにデータを元へ戻す
abstract class ApiTestSupport {

	protected static final String PASSWORD = "test-pass-123";

	@Autowired
	protected MockMvc mvc;

	protected ResultActions send(String path, String username, String password, MockHttpSession session) throws Exception {
		String json = "{\"username\":\"%s\",\"password\":\"%s\"}".formatted(username, password);
		return mvc.perform(withCsrf(post(path)).session(session).contentType(MediaType.APPLICATION_JSON).content(json));
	}

	/** 利用者を登録して、ログイン済みのセッションを返す。 */
	protected MockHttpSession signup(String username) throws Exception {
		var session = new MockHttpSession();
		send("/api/signup", username, PASSWORD, session);
		return session;
	}

	/** 画面と同じように、受け取ったトークンをクッキーとヘッダーの両方で送る。 */
	protected MockHttpServletRequestBuilder withCsrf(MockHttpServletRequestBuilder request) throws Exception {
		Cookie token = mvc.perform(get("/api/csrf")).andReturn().getResponse().getCookie("XSRF-TOKEN");
		return request.cookie(token).header("X-XSRF-TOKEN", token.getValue());
	}
}
