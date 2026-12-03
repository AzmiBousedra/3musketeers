package appointmenttracking.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import appointmenttracking.TimeSlot;
import appointmenttracking.types.TimeslotStatus;

// A slot row belongs to its professional (Availability has no table), so new
// slots are written through insert(slot, professionalId) by the professional's mapper.
public class TimeSlotMapper extends AbstractMapper<TimeSlot> {

	public TimeSlotMapper(DatabaseConnection db) {
		super(db);
	}

	public List<TimeSlot> findByProfessional(int professionalId) {
		return query(selectSql() + " WHERE professional_id = ? ORDER BY slot_id", professionalId);
	}

	// Runs inside the caller's transaction; existing slots are updated in place
	public void insert(TimeSlot slot, int professionalId) throws SQLException {
		execute("INSERT INTO time_slot (slot_id, professional_id, date, start_time, end_time, status) "
				+ "VALUES (?, ?, ?, ?, ?, ?) ON CONFLICT (slot_id) DO UPDATE SET status = excluded.status",
				slot.getSlotId(), professionalId, slot.getDate(), slot.getStartTime(), slot.getEndTime(),
				slot.getStatus());
		identityMap.put(slot.getSlotId(), slot);
	}

	@Override
	protected TimeSlot load(ResultSet row) throws SQLException {
		TimeSlot slot = new TimeSlot(LocalDate.parse(row.getString("date")),
				LocalTime.parse(row.getString("start_time")), LocalTime.parse(row.getString("end_time")));
		slot.setSlotId(row.getInt("slot_id"));
		slot.setStatus(TimeslotStatus.valueOf(row.getString("status")));
		return slot;
	}

	@Override
	protected void doInsert(TimeSlot slot) {
		throw new UnsupportedOperationException("a time slot is inserted with its professional");
	}

	@Override
	protected void doUpdate(TimeSlot slot) throws SQLException {
		execute("UPDATE time_slot SET date = ?, start_time = ?, end_time = ?, status = ? WHERE slot_id = ?",
				slot.getDate(), slot.getStartTime(), slot.getEndTime(), slot.getStatus(), slot.getSlotId());
	}

	@Override
	protected String tableName() {
		return "time_slot";
	}

	@Override
	protected String idColumn() {
		return "slot_id";
	}

	@Override
	protected int idOf(TimeSlot slot) {
		return slot.getSlotId();
	}
}
