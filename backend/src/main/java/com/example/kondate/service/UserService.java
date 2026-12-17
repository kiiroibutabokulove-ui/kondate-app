package com.example.kondate.service;

import com.example.kondate.dto.SettingsForm;
import com.example.kondate.entity.User;
import com.example.kondate.repository.UserRepository;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService implements UserDetailsService {

	private static final String DUPLICATED = "このユーザー名は既に使われています";

	private final UserRepository users;
	private final PasswordEncoder passwordEncoder;

	public UserService(UserRepository users, PasswordEncoder passwordEncoder) {
		this.users = users;
		this.passwordEncoder = passwordEncoder;
	}

	public User signup(String username, String password) {
		String name = normalize(username);
		if (users.existsByUsername(name)) {
			throw new BadInputException(DUPLICATED);
		}
		try {
			return users.saveAndFlush(new User(name, passwordEncoder.encode(password)));
		} catch (DataIntegrityViolationException e) {
			// 上の確認のすぐ後に、同じ名前がほかの人に登録された場合
			throw new BadInputException(DUPLICATED);
		}
	}

	/** ログイン中の利用者を取り出す。 */
	public User current(Authentication authentication) {
		return users.findByUsername(authentication.getName())
				.orElseThrow(() -> new UsernameNotFoundException("利用者が見つかりません"));
	}

	public User changeSettings(Authentication authentication, SettingsForm form) {
		User user = current(authentication);
		user.changeSettings(form.familySize(), form.noSpicy(), form.weekdayMaxMinutes(), form.adventurousPerWeek(),
				IngredientWords.clean(form.dislikedIngredients()));
		return users.save(user);
	}

	/** ログインの時に Spring Security から呼ばれる。 */
	@Override
	public UserDetails loadUserByUsername(String username) {
		User user = users.findByUsername(normalize(username))
				.orElseThrow(() -> new UsernameNotFoundException("利用者が見つかりません"));
		return org.springframework.security.core.userdetails.User.withUsername(user.getUsername())
				.password(user.getPassword())
				.roles("USER")
				.build();
	}

	/** 「 Hanako 」と「hanako」を同じ名前として扱う。 */
	private static String normalize(String username) {
		return username.strip().toLowerCase(Locale.ROOT);
	}
}
