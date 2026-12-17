package com.example.kondate.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** 1週間分の献立。1つの家庭に、週ごとに1つ。 */
@Entity
@Table(name = "weekly_plans", uniqueConstraints = @UniqueConstraint(columnNames = { "user_id", "start_date" }))
public class WeeklyPlan {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id")
	private User user;

	/** その週の月曜日。 */
	@Column(nullable = false)
	private LocalDate startDate;

	@OneToMany(mappedBy = "plan", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("id")
	private List<PlanItem> items = new ArrayList<>();

	protected WeeklyPlan() {
	}

	/** 7日 × 種類の数だけ、空の欄を用意する。 */
	public WeeklyPlan(User user, LocalDate startDate, List<Category> categories) {
		this.user = user;
		this.startDate = startDate;
		for (int day = 0; day < 7; day++) {
			for (Category category : categories) {
				items.add(new PlanItem(this, day, category));
			}
		}
	}

	public Long getId() {
		return id;
	}

	public User getUser() {
		return user;
	}

	public LocalDate getStartDate() {
		return startDate;
	}

	public List<PlanItem> getItems() {
		return items;
	}
}
