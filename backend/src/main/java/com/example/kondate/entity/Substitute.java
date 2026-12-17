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

/** 材料が無い時の代わり。1つの材料に、いくつでも付けられる。 */
@Entity
@Table(name = "substitutes", uniqueConstraints = @UniqueConstraint(columnNames = { "ingredient_id", "name" }))
public class Substitute {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "ingredient_id")
	private Ingredient ingredient;

	/** 代わりになる物。「省いてもOK」「代わりなし」のこともある。 */
	@Column(nullable = false, length = 50)
	private String name;

	/** 使う量や、味の違い。 */
	@Column(nullable = false, length = 200)
	private String note;

	protected Substitute() {
	}

	public Substitute(Ingredient ingredient, String name, String note) {
		this.ingredient = ingredient;
		this.name = name;
		this.note = note;
	}

	public Ingredient getIngredient() {
		return ingredient;
	}

	public String getName() {
		return name;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}
}
