package org.zkoss.reference.component.input;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.zkoss.bind.annotation.Command;
import org.zkoss.bind.annotation.NotifyChange;

/**
 * ViewModel for daterangebox-binding.zul (ZK 11.0.0, ZK-6123).
 */
public class DaterangeboxBindingVM {
	private LocalDate checkIn = LocalDate.of(2026, 12, 1);
	private LocalDate checkOut = LocalDate.of(2026, 12, 15);
	private LocalDateTime start = LocalDateTime.of(2026, 12, 1, 9, 0);
	private LocalDateTime end = LocalDateTime.of(2026, 12, 3, 17, 30);

	public LocalDate getCheckIn() {
		return checkIn;
	}

	public void setCheckIn(LocalDate checkIn) {
		this.checkIn = checkIn;
	}

	public LocalDate getCheckOut() {
		return checkOut;
	}

	public void setCheckOut(LocalDate checkOut) {
		this.checkOut = checkOut;
	}

	public LocalDateTime getStart() {
		return start;
	}

	public void setStart(LocalDateTime start) {
		this.start = start;
	}

	public LocalDateTime getEnd() {
		return end;
	}

	public void setEnd(LocalDateTime end) {
		this.end = end;
	}

	/** Moves the stay one week ahead from the ViewModel side. */
	@Command
	@NotifyChange({"checkIn", "checkOut"})
	public void nextWeek() {
		checkIn = checkIn.plusWeeks(1);
		checkOut = checkOut.plusWeeks(1);
	}

	/** Moves the meeting one day ahead from the ViewModel side. */
	@Command
	@NotifyChange({"start", "end"})
	public void nextDay() {
		start = start.plusDays(1);
		end = end.plusDays(1);
	}
}
