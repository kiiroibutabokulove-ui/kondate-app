package com.example.kondate.service;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import org.springframework.stereotype.Component;

/** 今日と、週の始まり（月曜日）を答える。 */
@Component
public class WeekCalendar {

	private final Clock clock;

	public WeekCalendar(Clock clock) {
		this.clock = clock;
	}

	public LocalDate today() {
		return LocalDate.now(clock);
	}

	/** week は this（今週）か next（来週）。 */
	public LocalDate startDateOf(String week) {
		LocalDate monday = today().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
		return switch (week) {
			case "this" -> monday;
			case "next" -> monday.plusWeeks(1);
			default -> throw new BadInputException("週は今週か来週を選んでください");
		};
	}
}
