package com.example.kondate;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.ResultActions;

/** 買い物メモのテスト。 */
class ShoppingMemoApiTest extends ApiTestSupport {

	private static final String PATH = "/api/shopping-memos";

	private MockHttpSession taro;

	@BeforeEach
	void ログインしておく() throws Exception {
		taro = signup("taro");
	}

	@Test
	void 区切って書くと_1つずつメモに入る() throws Exception {
		add("洗剤、 牛乳 2本　,洗剤、、", taro).andExpect(status().isOk());

		find(taro).andExpect(jsonPath("$", hasSize(2)))
				.andExpect(jsonPath("$[0].name").value("洗剤"))
				.andExpect(jsonPath("$[1].name").value("牛乳 2本"))
				.andExpect(jsonPath("$[0].bought").value(false));
	}

	@Test
	void 買った物だけを_まとめて消せる() throws Exception {
		Integer id = JsonPath.read(body(add("洗剤、牛乳", taro)), "$[0].id");
		check(id, true, taro).andExpect(status().isNoContent());
		find(taro).andExpect(jsonPath("$[0].bought").value(true));

		mvc.perform(withCsrf(delete(PATH + "/bought")).session(taro)).andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1))).andExpect(jsonPath("$[0].name").value("牛乳"));
	}

	@Test
	void 買った物をもう一度書くと_買う物に戻る() throws Exception {
		Integer id = JsonPath.read(body(add("洗剤", taro)), "$[0].id");
		check(id, true, taro);

		add("洗剤", taro).andExpect(jsonPath("$", hasSize(1))).andExpect(jsonPath("$[0].bought").value(false));
	}

	@Test
	void 空や長すぎる名前や_51個目は断る() throws Exception {
		add("", taro).andExpect(status().isBadRequest());
		add("　、 ", taro).andExpect(status().isBadRequest());
		add("あ".repeat(51), taro).andExpect(status().isBadRequest());

		String fifty = IntStream.range(0, 50).mapToObj(i -> "物" + i).collect(Collectors.joining("、"));
		add(fifty, taro).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(50)));
		add("洗剤", taro).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value(containsString("50個まで")));
	}

	@Test
	void 他の家庭のメモは_見ることも変えることも消すこともできない() throws Exception {
		Integer id = JsonPath.read(body(add("ひみつの買い物", taro)), "$[0].id");
		check(id, true, taro);
		MockHttpSession hanako = signup("hanako");

		find(hanako).andExpect(jsonPath("$", hasSize(0)));
		check(id, false, hanako).andExpect(status().isNotFound());
		mvc.perform(withCsrf(delete(PATH + "/bought")).session(hanako)).andExpect(status().isOk());
		find(taro).andExpect(jsonPath("$", hasSize(1))).andExpect(jsonPath("$[0].bought").value(true));
	}

	@Test
	void ログインしていないと使えない() throws Exception {
		mvc.perform(get(PATH)).andExpect(status().isUnauthorized());
	}

	private ResultActions find(MockHttpSession session) throws Exception {
		return mvc.perform(get(PATH).session(session)).andExpect(status().isOk());
	}

	private ResultActions add(String names, MockHttpSession session) throws Exception {
		return mvc.perform(withCsrf(post(PATH)).session(session).contentType(MediaType.APPLICATION_JSON)
				.content("{\"names\":\"" + names + "\"}"));
	}

	private ResultActions check(Integer id, boolean bought, MockHttpSession session) throws Exception {
		return mvc.perform(withCsrf(put(PATH + "/" + id)).session(session).contentType(MediaType.APPLICATION_JSON)
				.content("{\"bought\":" + bought + "}"));
	}

	private static String body(ResultActions result) throws Exception {
		return result.andReturn().getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
	}
}
