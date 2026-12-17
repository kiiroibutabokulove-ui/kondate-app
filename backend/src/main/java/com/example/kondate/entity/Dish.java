package com.example.kondate.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** 料理。 */
@Entity
@Table(name = "dishes")
public class Dish {

	/** この時間以内で作れる料理を「時短」とする。 */
	private static final int QUICK_MINUTES = 15;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** 登録した利用者。null は、最初から入っている共通の料理。 */
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id")
	private User user;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "category_id")
	private Category category;

	@Column(nullable = false, length = 50)
	private String name;

	@Column(nullable = false)
	private int cookMinutes;

	@Column(nullable = false)
	private boolean spicy;

	/** 主菜だけに入る。 */
	@Enumerated(EnumType.STRING)
	@Column(length = 10)
	private MainType mainType;

	/** 作り方。1行に1手順。 */
	@Column(length = 2000)
	private String steps;

	/** 失敗しないためのコツ。共通の料理だけに入る。 */
	@Column(length = 200)
	private String tip;

	/** どんな味か。食べたことのない人が多い「変わり種」の料理だけに入る。 */
	@Column(length = 200)
	private String taste;

	@Column(length = 500)
	private String memo;

	/** 参考にしたレシピのURL。 */
	@Column(length = 500)
	private String recipeUrl;

	@OneToMany(mappedBy = "dish", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("id")
	private List<DishIngredient> ingredients = new ArrayList<>();

	@ManyToMany
	@JoinTable(name = "dish_genres", joinColumns = @JoinColumn(name = "dish_id"),
			inverseJoinColumns = @JoinColumn(name = "genre_id"))
	@OrderBy("id")
	private Set<Genre> genres = new LinkedHashSet<>();

	protected Dish() {
	}

	public Dish(User user, Category category, String name, int cookMinutes, boolean spicy) {
		this.user = user;
		changeBasics(category, name, cookMinutes, spicy);
	}

	public final void changeBasics(Category category, String name, int cookMinutes, boolean spicy) {
		this.category = category;
		this.name = name;
		this.cookMinutes = cookMinutes;
		this.spicy = spicy;
	}

	public void addIngredient(Ingredient ingredient, String amount) {
		ingredients.add(new DishIngredient(this, ingredient, amount));
	}

	public void addGenre(Genre genre) {
		genres.add(genre);
	}

	/** 最初から入っている共通の料理かどうか。 */
	public boolean isCommon() {
		return user == null;
	}

	/** この利用者が登録した料理かどうか。 */
	public boolean isOwnedBy(User other) {
		return user != null && user.getId().equals(other.getId());
	}

	public Long getId() {
		return id;
	}

	public User getUser() {
		return user;
	}

	public Category getCategory() {
		return category;
	}

	public String getName() {
		return name;
	}

	public int getCookMinutes() {
		return cookMinutes;
	}

	/** 時短の料理かどうか。調理時間から決まるので、保存はしない。 */
	public boolean isQuick() {
		return cookMinutes <= QUICK_MINUTES;
	}

	public boolean isSpicy() {
		return spicy;
	}

	public MainType getMainType() {
		return mainType;
	}

	public void setMainType(MainType mainType) {
		this.mainType = mainType;
	}

	public String getMemo() {
		return memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public Set<Genre> getGenres() {
		return genres;
	}

	public String getSteps() {
		return steps;
	}

	public void setSteps(String steps) {
		this.steps = steps;
	}

	public String getTip() {
		return tip;
	}

	public void setTip(String tip) {
		this.tip = tip;
	}

	/** 変わり種の料理かどうか。 */
	public boolean isAdventurous() {
		return taste != null;
	}

	public String getTaste() {
		return taste;
	}

	public void setTaste(String taste) {
		this.taste = taste;
	}

	public String getRecipeUrl() {
		return recipeUrl;
	}

	public void setRecipeUrl(String recipeUrl) {
		this.recipeUrl = recipeUrl;
	}

	public List<DishIngredient> getIngredients() {
		return ingredients;
	}
}
