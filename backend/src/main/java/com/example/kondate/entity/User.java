package com.example.kondate.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.annotations.ColumnDefault;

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

	/** おまかせ献立に入れる変わり種の数（週に何品まで）。 */
	@Column(nullable = false)
	@ColumnDefault("1")
	private int adventurousPerWeek = 1;

	/** 家族の人数。材料と買い物の量を、この人数分で出す。 */
	@Column(nullable = false)
	@ColumnDefault("4")
	private int familySize = 4;

	/** 苦手な食材。この食材を使う料理は、おまかせで選ばない。 */
	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "disliked_ingredients", joinColumns = @JoinColumn(name = "user_id"))
	@OrderColumn(name = "position")
	@Column(name = "name", nullable = false, length = 50)
	private List<String> dislikedIngredients = new ArrayList<>();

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

	public int getAdventurousPerWeek() {
		return adventurousPerWeek;
	}

	public int getFamilySize() {
		return familySize;
	}

	public List<String> getDislikedIngredients() {
		return dislikedIngredients;
	}

	public void changeSettings(int familySize, boolean noSpicy, Integer weekdayMaxMinutes, int adventurousPerWeek,
			List<String> dislikedIngredients) {
		this.familySize = familySize;
		this.noSpicy = noSpicy;
		this.weekdayMaxMinutes = weekdayMaxMinutes;
		this.adventurousPerWeek = adventurousPerWeek;
		this.dislikedIngredients = new ArrayList<>(dislikedIngredients);
	}
}
