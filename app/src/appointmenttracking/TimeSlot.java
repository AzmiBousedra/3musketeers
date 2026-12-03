package appointmenttracking;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

import appointmenttracking.types.TimeSlotStatus;

public class TimeSlot {

	private static int nextId = 1;

	private int slotId;
	private LocalDate date;
	private LocalTime startTime;
	private LocalTime endTime;
	private TimeSlotStatus status;
	private Availability availability;

	public TimeSlot(LocalDate date, LocalTime startTime, LocalTime endTime) {
		if (date == null || startTime == null || endTime == null) {
			throw new IllegalArgumentException("date, start time and end time are required");
		}
		// OCL StartBeforeEnd
		if (!startTime.isBefore(endTime)) {
			throw new IllegalArgumentException("start time must be before end time");
		}
		this.slotId = nextId++;
		this.date = date;
		this.startTime = startTime;
		this.endTime = endTime;
		this.status = TimeSlotStatus.Available;
	}

	public int getSlotId() {
		return slotId;
	}

	// used by TimeSlotMapper when loading a stored slot
	public void setSlotId(int slotId) {
		this.slotId = slotId;
		nextId = Math.max(nextId, slotId + 1);
	}

	public void setStatus(TimeSlotStatus status) {
		this.status = status;
	}

	public TimeSlotStatus getStatus() {
		return status;
	}

	public LocalDate getDate() {
		return date;
	}

	public LocalTime getStartTime() {
		return startTime;
	}

	public LocalTime getEndTime() {
		return endTime;
	}

	public int getDuration() {
		return (int) Duration.between(startTime, endTime).toMinutes();
	}

	public boolean overlaps(TimeSlot other) {
		return date.equals(other.date) && startTime.isBefore(other.endTime) && other.startTime.isBefore(endTime);
	}

	public HealthcareProfessional getProfessional() {
		return availability == null ? null : availability.getOwner();
	}

	void setAvailability(Availability availability) {
		if (this.availability != null && this.availability != availability) {
			throw new IllegalStateException("time slot already belongs to another availability");
		}
		this.availability = availability;
	}
}