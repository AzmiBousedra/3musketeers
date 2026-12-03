package appointmenttracking.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;

import appointmenttracking.Specialty;

public class SpecialtyMapper extends AbstractMapper<Specialty> {

	public SpecialtyMapper(DatabaseConnection db) {
		super(db);
	}

	@Override
	protected Specialty load(ResultSet row) throws SQLException {
		Specialty specialty = new Specialty(row.getString("name"));
		specialty.setSpecialtyId(row.getInt("specialty_id"));
		return specialty;
	}

	@Override
	protected void doInsert(Specialty specialty) throws SQLException {
		execute("INSERT INTO specialty (specialty_id, name) VALUES (?, ?)", specialty.getSpecialtyId(),
				specialty.getName());
	}

	@Override
	protected void doUpdate(Specialty specialty) throws SQLException {
		execute("UPDATE specialty SET name = ? WHERE specialty_id = ?", specialty.getName(),
				specialty.getSpecialtyId());
	}

	@Override
	protected String tableName() {
		return "specialty";
	}

	@Override
	protected String idColumn() {
		return "specialty_id";
	}

	@Override
	protected int idOf(Specialty specialty) {
		return specialty.getSpecialtyId();
	}
}
