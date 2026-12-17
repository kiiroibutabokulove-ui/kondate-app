package com.example.kondate.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** 利用者。1アカウント＝1家庭。 */
@Entity
@Table(name = "users")
public class User {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true, length = 20)
	private String username;

	/** ハッシュにしたパスワード。元の文字は保存しない。 */
	@Column(nullable = false)
	private String password;

	@Column(nullable = false)
	private boolean noSpicy = false;

	/** 平日の調理時間の上限（分）。null は上限なし。 */
	private Integer weekdayMaxMinutes;

	protected User() {
	}

	public User(String username, String password) {
		this.username = username;
		this.password = password;
	}

	public Long getId() {
		return id;
	}

	public String getUsername() {
		return username;
	}

	public String getPassword() {
		return password;
	}

	public boolean isNoSpicy() {
		return noSpicy;
	}

	public Integer getWeekdayMaxMinutes() {
		return weekdayMaxMinutes;
	}
}
