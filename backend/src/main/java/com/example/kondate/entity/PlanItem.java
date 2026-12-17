package com.example.kondate.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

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

	public void setDish(Dish dish) {
		this.dish = dish;
	}
}
