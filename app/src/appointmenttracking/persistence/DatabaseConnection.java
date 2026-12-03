package appointmenttracking.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

// Single SQLite connection shared by all mappers (System Data Model, Iteration III)
public class DatabaseConnection {

	// Tables, CHECKs and the partial unique index follow artifacts/Data_Model.png
	private static final String SCHEMA = """
			CREATE TABLE IF NOT EXISTS user (
				user_id INTEGER PRIMARY KEY,
				password TEXT NOT NULL,
				first_name TEXT NOT NULL,
				last_name TEXT NOT NULL);
			CREATE TABLE IF NOT EXISTS specialty (
				specialty_id INTEGER PRIMARY KEY,
				name TEXT NOT NULL UNIQUE);
			CREATE TABLE IF NOT EXISTS healthcare_professional (
				user_id INTEGER PRIMARY KEY REFERENCES user(user_id),
				specialty_id INTEGER NOT NULL REFERENCES specialty(specialty_id),
				title TEXT NOT NULL,
				external INTEGER NOT NULL);
			CREATE TABLE IF NOT EXISTS patient (
				user_id INTEGER PRIMARY KEY REFERENCES user(user_id),
				date_of_birth TEXT NOT NULL,
				phone_number TEXT NOT NULL,
				ramq_number TEXT UNIQUE,
				insurance_provider TEXT,
				insurance_number TEXT);
			CREATE TABLE IF NOT EXISTS administrative_staff (
				user_id INTEGER PRIMARY KEY REFERENCES user(user_id),
				role TEXT NOT NULL);
			CREATE TABLE IF NOT EXISTS medical_service (
				service_id INTEGER PRIMARY KEY,
				name TEXT NOT NULL,
				duration INTEGER NOT NULL,
				referral INTEGER NOT NULL);
			CREATE TABLE IF NOT EXISTS time_slot (
				slot_id INTEGER PRIMARY KEY,
				professional_id INTEGER NOT NULL REFERENCES healthcare_professional(user_id),
				date TEXT NOT NULL,
				start_time TEXT NOT NULL,
				end_time TEXT NOT NULL,
				status TEXT NOT NULL CHECK (status IN ('Available', 'Booked')),
				CHECK (start_time < end_time));
			CREATE TABLE IF NOT EXISTS referral (
				referral_id INTEGER PRIMARY KEY,
				patient_id INTEGER NOT NULL REFERENCES patient(user_id),
				referring_professional_id INTEGER NOT NULL REFERENCES healthcare_professional(user_id),
				requested_professional_id INTEGER REFERENCES healthcare_professional(user_id),
				requested_specialty_id INTEGER REFERENCES specialty(specialty_id),
				type TEXT NOT NULL CHECK (type IN ('None', 'SpecialistReferral')),
				clinical_reason TEXT NOT NULL,
				priority TEXT NOT NULL CHECK (priority IN ('Urgent', 'Normal')),
				status TEXT NOT NULL CHECK (status IN ('Requested', 'Confirmed', 'Denied')),
				CHECK (requested_professional_id IS NOT NULL OR requested_specialty_id IS NOT NULL));
			CREATE TABLE IF NOT EXISTS appointment (
				appointment_id INTEGER PRIMARY KEY,
				patient_id INTEGER NOT NULL REFERENCES patient(user_id),
				slot_id INTEGER NOT NULL REFERENCES time_slot(slot_id),
				service_id INTEGER NOT NULL REFERENCES medical_service(service_id),
				referral_id INTEGER REFERENCES referral(referral_id),
				booked_by_staff_id INTEGER REFERENCES administrative_staff(user_id),
				status TEXT NOT NULL CHECK (status IN ('Booked', 'Canceled')),
				arrival_time TEXT,
				additional_notes TEXT);
			CREATE UNIQUE INDEX IF NOT EXISTS one_live_appt_per_slot ON appointment(slot_id) WHERE status <> 'Canceled';
			CREATE TABLE IF NOT EXISTS consultation (
				consultation_id INTEGER PRIMARY KEY,
				patient_id INTEGER NOT NULL REFERENCES patient(user_id),
				appointment_id INTEGER UNIQUE REFERENCES appointment(appointment_id),
				date TEXT NOT NULL,
				observations TEXT NOT NULL,
				diagnosis TEXT NOT NULL,
				recommendations TEXT NOT NULL,
				follow_up_requirements TEXT NOT NULL);
			CREATE TABLE IF NOT EXISTS resource (
				resource_id INTEGER PRIMARY KEY,
				name TEXT NOT NULL,
				resource_type TEXT NOT NULL CHECK (resource_type IN ('Room', 'Equipment', 'StaffResourceRole')),
				room_number INTEGER,
				equipment_type TEXT CHECK (equipment_type IN ('Diagnostic', 'Therapeutic', 'Life Support', 'Patient Monitoring')),
				role_title TEXT);
			CREATE TABLE IF NOT EXISTS appointment_resource (
				appointment_id INTEGER NOT NULL REFERENCES appointment(appointment_id),
				resource_id INTEGER NOT NULL REFERENCES resource(resource_id),
				PRIMARY KEY (appointment_id, resource_id));
			CREATE TABLE IF NOT EXISTS service_resource (
				service_id INTEGER NOT NULL REFERENCES medical_service(service_id),
				resource_id INTEGER NOT NULL REFERENCES resource(resource_id),
				PRIMARY KEY (service_id, resource_id));
			CREATE TABLE IF NOT EXISTS waitlist_entry (
				entry_id INTEGER PRIMARY KEY,
				patient_id INTEGER NOT NULL REFERENCES patient(user_id),
				service_id INTEGER NOT NULL REFERENCES medical_service(service_id),
				preferred_professional_id INTEGER REFERENCES healthcare_professional(user_id),
				preferred_specialty_id INTEGER REFERENCES specialty(specialty_id),
				priority TEXT NOT NULL CHECK (priority IN ('Normal', 'Urgent')),
				referral_type TEXT CHECK (referral_type IN ('None', 'SpecialistReferral')),
				description TEXT,
				date_added TEXT NOT NULL,
				preferred_start_date TEXT,
				preferred_end_date TEXT,
				status TEXT NOT NULL CHECK (status IN ('Waiting', 'Fulfilled', 'Removed')),
				CHECK (preferred_professional_id IS NOT NULL OR preferred_specialty_id IS NOT NULL
					OR (preferred_start_date IS NOT NULL AND preferred_end_date IS NOT NULL)));
			CREATE TABLE IF NOT EXISTS appointment_offer (
				offer_id INTEGER PRIMARY KEY,
				entry_id INTEGER NOT NULL REFERENCES waitlist_entry(entry_id),
				slot_id INTEGER NOT NULL REFERENCES time_slot(slot_id),
				appointment_id INTEGER REFERENCES appointment(appointment_id),
				offer_date TEXT NOT NULL,
				status TEXT NOT NULL CHECK (status IN ('Pending', 'Accepted', 'Declined')))
			""";

	private String url;
	private Connection connection;

	public DatabaseConnection(String url) {
		this.url = url;
	}

	public Connection getConnection() throws SQLException {
		if (connection == null) {
			connection = DriverManager.getConnection(url);
			try (Statement statement = connection.createStatement()) {
				statement.execute("PRAGMA foreign_keys = ON"); // SQLite leaves FKs off per connection
			}
		}
		return connection;
	}

	public void begin() throws SQLException {
		getConnection().setAutoCommit(false);
	}

	public void commit() throws SQLException {
		connection.commit();
		connection.setAutoCommit(true);
	}

	public void rollback() throws SQLException {
		connection.rollback();
		connection.setAutoCommit(true);
	}

	public void initSchema() {
		try (Statement statement = getConnection().createStatement()) {
			for (String sql : SCHEMA.split(";")) {
				statement.execute(sql);
			}
		} catch (SQLException e) {
			throw new IllegalStateException("Could not create the database schema: " + e.getMessage(), e);
		}
	}

	public void close() throws SQLException {
		if (connection != null) {
			connection.close();
			connection = null;
		}
	}
}
