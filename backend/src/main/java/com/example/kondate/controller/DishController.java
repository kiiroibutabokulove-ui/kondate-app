package com.example.kondate.controller;

import com.example.kondate.dto.DishDetail;
import com.example.kondate.dto.DislikedCheck;
import com.example.kondate.dto.DishForm;
import com.example.kondate.dto.DishSummary;
import com.example.kondate.entity.User;
import com.example.kondate.service.BadInputException;
import com.example.kondate.service.DishService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** 料理の一覧・詳細・登録・編集・削除。 */
@RestController
@RequestMapping("/api/dishes")
public class DishController {

	private final DishService dishService;
	private final UserService userService;

	public DishController(DishService dishService, UserService userService) {
		this.dishService = dishService;
		this.userService = userService;
	}

	@GetMapping
	public List<DishSummary> list(@RequestParam(required = false) Long category,
			@RequestParam(required = false) Long genre, @RequestParam(required = false) Integer maxMinutes,
			@RequestParam(required = false) Boolean spicy, @RequestParam(required = false) Boolean adventurous,
			@RequestParam(required = false) String ingredient, Authentication authentication) {
		return dishService.search(userService.current(authentication), category, genre, maxMinutes, spicy,
				adventurous, ingredient);
	}

	/** 苦手な食材を保存する前に、何が外れるかを見る。 */
	@GetMapping("/disliked-check")
	public DislikedCheck checkDisliked(@RequestParam List<String> words, Authentication authentication) {
		if (words.size() > 20) {
			throw new BadInputException("苦手な食材は20個までにしてください");
		}
		return dishService.checkDisliked(userService.current(authentication), words);
	}

	/** forFamily を付けると、4人分で書いた量を家族の人数分に直して返す。 */
	@GetMapping("/{id}")
	public DishDetail detail(@PathVariable Long id, @RequestParam(defaultValue = "false") boolean forFamily,
			Authentication authentication) {
		User user = userService.current(authentication);
		return forFamily ? dishService.detailForFamily(user, id) : dishService.detail(user, id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public DishDetail create(@Valid @RequestBody DishForm form, Authentication authentication) {
		return dishService.create(userService.current(authentication), form);
	}

	@PutMapping("/{id}")
	public DishDetail update(@PathVariable Long id, @Valid @RequestBody DishForm form, Authentication authentication) {
		return dishService.update(userService.current(authentication), id, form);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id, Authentication authentication) {
		dishService.delete(userService.current(authentication), id);
	}
}
