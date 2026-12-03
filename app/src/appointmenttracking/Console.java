package appointmenttracking;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import appointmenttracking.lists.*;
import appointmenttracking.persistence.*;
import appointmenttracking.types.ReferralType;

// Controller Console in the class diagram
public class Console {

	static final String CSV_HEADER = "First Name,Last Name,Title,Specialty,Date,Start,End";

	private User currentUser;
	private PatientList patientList;
	private StaffList staffList;
	private ReferralList referralList;
	private AppointmentList appointmentList;
	private SpecialtyList specialtyList;
	private ServiceList serviceList;
	private DatabaseConnection db;
	private Patient selectedPatient;

	public Console(String databaseFile) {
		db = new DatabaseConnection("jdbc:sqlite:" + databaseFile);
		db.initSchema();

		// one mapper per class, shared so every list sees the same identity map
		SpecialtyMapper specialtyMapper = new SpecialtyMapper(db);
		ServiceMapper serviceMapper = new ServiceMapper(db);
		TimeSlotMapper timeSlotMapper = new TimeSlotMapper(db);
		HealthcareProfessionalMapper hcpMapper = new HealthcareProfessionalMapper(db, specialtyMapper, timeSlotMapper);
		PatientMapper patientMapper = new PatientMapper(db);

		specialtyList = new SpecialtyList(specialtyMapper);
		serviceList = new ServiceList(serviceMapper);
		staffList = new StaffList(new StaffMapper(db), hcpMapper);
		patientList = new PatientList(patientMapper);
		appointmentList = new AppointmentList(
				new AppointmentMapper(db, patientMapper, hcpMapper, serviceMapper, timeSlotMapper), timeSlotMapper);
		referralList = new ReferralList(new ReferralMapper(db, patientMapper, hcpMapper, specialtyMapper));

		// shortcut: fixed service catalogue seeded into an empty database, no UC manages services
		if (serviceList.getServices().isEmpty()) {
			serviceList.addService(new MedicalService(1, "General consultation", 30, false));
			serviceList.addService(new MedicalService(2, "Follow-up visit", 15, false));
			serviceList.addService(new MedicalService(3, "Specialist consultation", 60, true));
		}
	}

	public StaffList getStaffList() {
		return staffList;
	}

	public SpecialtyList getSpecialtyList() {
		return specialtyList;
	}

	public ServiceList getServiceList() {
		return serviceList;
	}

	// Login
	public User login(int id, String password) {
		User user = findUserById(id);
		if (user == null || password == null || user.getPassword() == null || user.getPassword().isEmpty()
				|| !password.equals(user.getPassword())) {
			throw new IllegalArgumentException("invalid id or password");
		}
		currentUser = user;
		clearSelection();
		return user;
	}

	private User findUserById(int id) {
		Patient patient = patientList.findPatientById(id);
		if (patient != null) {
			return patient;
		}
		AdministrativeStaff admin = staffList.findStaff(id);
		if (admin != null) {
			return admin;
		}
		return staffList.findProfessionalById(id);
	}

	private void clearSelection() {
		selectedPatient = null;
	}

	// UC-22 Import Data from CSV
	public int importAvailabilities(String fileName) throws IOException {
		int imported = 0;
		int lineNumber = 0;
		try (BufferedReader reader = Files.newBufferedReader(Path.of(fileName), StandardCharsets.UTF_8)) {
			String line;
			while ((line = reader.readLine()) != null) {
				lineNumber++;
				if (lineNumber == 1 || line.isBlank()) {
					continue;
				}

				String[] fields = line.split(",", -1);
				if (fields.length != 7) {
					System.out.println("Line " + lineNumber + " skipped: expected 7 columns, found " + fields.length);
					continue;
				}
				try {
					String firstName = fields[0].trim();
					String lastName = fields[1].trim();
					String password = ""; // the availability CSV has no password column
					String title = fields[2].trim();
					String specialtyName = fields[3].trim();
					LocalDate date = LocalDate.parse(fields[4].trim());
					LocalTime start = LocalTime.parse(fields[5].trim());
					LocalTime end = LocalTime.parse(fields[6].trim());
					if (firstName.isEmpty() || lastName.isEmpty() || !start.isBefore(end)) {
						throw new IllegalArgumentException("missing name or start is not before end");
					}

					Specialty specialty = specialtyList.findSpecialty(specialtyName);
					if (specialty == null) {
						specialty = new Specialty(specialtyName);
						specialtyList.addSpecialty(specialty);
					}

					HealthcareProfessional professional = findProfessional(firstName, lastName);
					if (professional == null) {
						professional = new HealthcareProfessional(password, firstName, lastName, title, false,
								specialty);
						staffList.addProfessional(professional);
					}

					staffList.addTimeSlot(professional, new TimeSlot(date, start, end));
					imported++;
				} catch (RuntimeException e) {
					System.out.println("Line " + lineNumber + " skipped: " + e.getMessage());
				}
			}
		}
		return imported;
	}

	// UC-23 Export Availabilities to CSV
	public int exportAvailabilities(String fileName) throws IOException {
		int exported = 0;
		try (PrintWriter writer = new PrintWriter(Files.newBufferedWriter(Path.of(fileName), StandardCharsets.UTF_8))) {
			writer.println(CSV_HEADER);
			AvailabilityRange allDates = new AvailabilityRange(LocalDate.MIN, LocalDate.MAX);
			for (HealthcareProfessional professional : staffList.getProfessionals()) {
				for (TimeSlot slot : professional.getAvailability().findAvailableSlots(allDates)) {
					writer.println(String.join(",", professional.getFirstName(), professional.getLastName(),
							professional.getTitle(), professional.getSpecialty().getName(),
							slot.getDate().toString(), slot.getStartTime().toString(), slot.getEndTime().toString()));
					exported++;
				}
			}
		}
		return exported;
	}

	private HealthcareProfessional findProfessional(String firstName, String lastName) {
		for (HealthcareProfessional professional : staffList.getProfessionals()) {
			if (professional.getFullName().equalsIgnoreCase(firstName + " " + lastName)) {
				return professional;
			}
		}
		return null;
	}

	// UC-20 Search Availability
	public List<HealthcareProfessional> searchProfessionals(Specialty specialty, AvailabilityRange range) {

		return staffList.findAvailableProfessionals(specialty, range);
	}

	public List<TimeSlot> getAvailableSlots(HealthcareProfessional hcp, AvailabilityRange range) {

		return hcp.getAvailability().findAvailableSlots(range);
	}

	// UC-01 Book Appointment
	public Patient searchPatient(String insuranceNumber) {
		return patientList.findPatient(insuranceNumber);
	}

	// UC-05 Register Patient (extends UC-01 when the patient is not found)
	public Patient registerPatient(String firstName, String lastName, LocalDate dateOfBirth, String phoneNumber,
			String ramqNumber, String insuranceProvider, String insuranceNumber) {
		if (firstName.isBlank() || lastName.isBlank()) {
			throw new IllegalArgumentException("first and last name are required");
		}
		if (ramqNumber == null && insuranceNumber == null) {
			throw new IllegalArgumentException("a RAMQ or insurance number is required");
		}
		Patient patient = new Patient("", firstName, lastName, dateOfBirth, phoneNumber, ramqNumber,
				insuranceProvider, insuranceNumber);
		patientList.addPatient(patient);
		return patient;
	}

	public Patient selectPatient(String patientId) {
		int id = Integer.parseInt(patientId.trim());
		for (Patient p : patientList.getPatients()) {
			if (p.getId() == id) {
				return p;
			}
		}
		return null;
	}

	public Appointment requestAppointment(Patient patient, HealthcareProfessional hcp,
			MedicalService medicalService, TimeSlot timeSlot) {
		if (medicalService.requiresReferral()) {
			Referral referral = referralList.findReferral(patient, hcp, medicalService);
			if (referral == null) {
				throw new IllegalStateException("Referral needed but missing.");
			}
		}
		if (!timeSlot.isAvailable()) {
			throw new IllegalStateException("Time slot is no longer available.");
		}
		return appointmentList.createAppointment(patient, hcp, medicalService, timeSlot);
	}
	
	// Export Appointments to iCalendar
	public int exportAppointments(HealthcareProfessional hcp,
            LocalDate startDate, String fileName) throws IOException {

        List<Appointment> appointments = appointmentList.findByProfessional(hcp, startDate);

        ICalGateway gateway = new ICalGateway();
        gateway.exportProfessionalCalendar(appointments, fileName);

        return appointments.size();
    }

    public int exportAppointments(Patient patient, LocalDate startDate, String fileName) throws IOException {

        List<Appointment> appointments = appointmentList.findByPatient(patient, startDate);

        ICalGateway gateway = new ICalGateway();
        gateway.exportPatientCalendar(appointments, fileName);

        return appointments.size();
    }

    public int exportAppointments(ReferralType type, LocalDate startDate, String fileName) throws IOException {

        List<Appointment> appointments = appointmentList.findByReferralType(type, startDate, referralList);

        ICalGateway gateway = new ICalGateway();
        gateway.exportReferralCalendar(appointments, fileName);

        return appointments.size();
    }
}
