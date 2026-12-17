package com.example.kondate.controller;

import com.example.kondate.dto.BoughtRequest;
import com.example.kondate.dto.MemoRequest;
import com.example.kondate.dto.MemoResponse;
import com.example.kondate.service.ShoppingMemoService;
import com.example.kondate.service.UserService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** 買い物メモ（献立のほかに買う物）。足した時と消した時は、新しい一覧を返す。 */
@RestController
@RequestMapping("/api/shopping-memos")
public class ShoppingMemoController {

	private final ShoppingMemoService memoService;
	private final UserService userService;

	public ShoppingMemoController(ShoppingMemoService memoService, UserService userService) {
		this.memoService = memoService;
		this.userService = userService;
	}

	@GetMapping
	public List<MemoResponse> find(Authentication authentication) {
		return memoService.find(userService.current(authentication));
	}

	@PostMapping
	public List<MemoResponse> add(@Valid @RequestBody MemoRequest request, Authentication authentication) {
		return memoService.add(userService.current(authentication), request.names());
	}

	@PutMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void check(@PathVariable Long id, @RequestBody BoughtRequest request, Authentication authentication) {
		memoService.check(userService.current(authentication), id, request.bought());
	}

	@DeleteMapping("/bought")
	public List<MemoResponse> removeBought(Authentication authentication) {
		return memoService.removeBought(userService.current(authentication));
	}
}
