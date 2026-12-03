package appointmenttracking;

import java.util.List;

import appointmenttracking.types.TimeSlotStatus;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;

public class Availability {

	private HealthcareProfessional owner;
	private List<TimeSlot> timeSlots = new ArrayList<>();

	public Availability(HealthcareProfessional owner) {
		this.owner = owner;
	}

	public HealthcareProfessional getOwner() {
		return owner;
	}

	public List<TimeSlot> getTimeSlots() {
		return Collections.unmodifiableList(timeSlots);
	}

	public boolean hasOverlap(TimeSlot slot) {
		for (TimeSlot existing : timeSlots) {
			if (existing.overlaps(slot)) {
				return true;
			}
		}
		return false;
	}

	public void addTimeSlot(TimeSlot slot) {
		if (slot == null) {
			throw new IllegalArgumentException("time slot is required");
		}
		if (hasOverlap(slot)) {
			throw new IllegalArgumentException("Time slot already exists");
		}
		slot.setAvailability(this);
		timeSlots.add(slot);
	}

	public List<TimeSlot> getTimeSlots() {
		return timeSlots;
	}

	public List<TimeSlot> findAvailableSlots(AvailabilityRange range) {
		List<TimeSlot> availableSlots = new ArrayList<>();

		for (TimeSlot slot : timeSlots) {
			if (slot.getStatus() == TimeSlotStatus.Available && range.containsDate(slot.getDate())) {
				availableSlots.add(slot);
			}
		}

		return availableSlots;
	}

	public int createAvailability(LocalDate startDate, LocalDate endDate, LocalTime startTime, LocalTime endTime,
			RepetitionPattern pattern, int duration) {
		if (startDate == null || endDate == null || startTime == null || endTime == null || pattern == null
				|| startDate.isAfter(endDate) || !startTime.isBefore(endTime) || duration <= 0) {
			throw new IllegalArgumentException("date, time, repetition pattern or duration is invalid");
		}

		int startMinute = startTime.getHour() * 60 + startTime.getMinute();
		int endMinute = endTime.getHour() * 60 + endTime.getMinute();

		List<TimeSlot> newSlots = new ArrayList<>();
		for (LocalDate date : pattern.generateDates(new AvailabilityRange(startDate, endDate))) {
			for (int minute = startMinute; minute + duration <= endMinute; minute += duration) {
				TimeSlot slot = new TimeSlot(date, LocalTime.of(minute / 60, minute % 60),
						LocalTime.of((minute + duration) / 60, (minute + duration) % 60));
				if (hasOverlap(slot)) {
					throw new IllegalArgumentException("Time slot already exists");
				}
				newSlots.add(slot);
			}
		}

		for (TimeSlot slot : newSlots) {
			addTimeSlot(slot);
		}
		return newSlots.size();
	}
}