package com.example.kondate.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/** 献立の1つの欄（何曜日の主菜、など）。 */
@Entity
@Table(name = "plan_items", uniqueConstraints = @UniqueConstraint(columnNames = { "plan_id", "day_index", "category_id" }))
public class PlanItem {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "plan_id")
	private WeeklyPlan plan;

	/** 0＝月曜 〜 6＝日曜。 */
	@Column(nullable = false)
	private int dayIndex;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "category_id")
	private Category category;

	/** 入っている料理。null は空の欄。 */
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "dish_id")
	private Dish dish;

	/** この料理の材料のうち、もう買った物。 */
	@ManyToMany
	@JoinTable(name = "plan_item_bought", joinColumns = @JoinColumn(name = "plan_item_id"),
			inverseJoinColumns = @JoinColumn(name = "ingredient_id"))
	private Set<Ingredient> bought = new HashSet<>();

	protected PlanItem() {
	}

	PlanItem(WeeklyPlan plan, int dayIndex, Category category) {
		this.plan = plan;
		this.dayIndex = dayIndex;
		this.category = category;
	}

	public Long getId() {
		return id;
	}

	public WeeklyPlan getPlan() {
		return plan;
	}

	public int getDayIndex() {
		return dayIndex;
	}

	public Category getCategory() {
		return category;
	}

	public Dish getDish() {
		return dish;
	}

	/** 料理を入れる。別の料理になったら、買った印も消す。 */
	public void setDish(Dish dish) {
		Long before = this.dish == null ? null : this.dish.getId();
		Long after = dish == null ? null : dish.getId();
		if (!Objects.equals(before, after)) {
			bought.clear();
		}
		this.dish = dish;
	}

	public Set<Ingredient> getBought() {
		return bought;
	}
}
