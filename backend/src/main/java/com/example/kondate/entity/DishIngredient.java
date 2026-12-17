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

/** どの料理に、どの材料を、どれだけ使うか。料理と材料をつなぐ中間テーブル。 */
@Entity
@Table(name = "dish_ingredients", uniqueConstraints = @UniqueConstraint(columnNames = { "dish_id", "ingredient_id" }))
public class DishIngredient {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "dish_id")
	private Dish dish;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "ingredient_id")
	private Ingredient ingredient;

	/** 「大さじ1」のような分量。 */
	@Column(length = 100)
	private String amount;

	protected DishIngredient() {
	}

	DishIngredient(Dish dish, Ingredient ingredient, String amount) {
		this.dish = dish;
		this.ingredient = ingredient;
		this.amount = amount;
	}

	public Ingredient getIngredient() {
		return ingredient;
	}

	public String getAmount() {
		return amount;
	}
}
