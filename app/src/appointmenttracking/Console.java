package appointmenttracking;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import appointmenttracking.lists.*;
import appointmenttracking.persistence.*;
import appointmenttracking.types.*;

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

	private Waitlist waitList;
	private ResourceList resourceList;

	public Console(String databaseFile) {
		db = new DatabaseConnection("jdbc:sqlite:" + databaseFile);
		db.initSchema();

		// one mapper per class, shared so every list sees the same identity map
		SpecialtyMapper specialtyMapper = new SpecialtyMapper(db);
		ResourceMapper resourceMapper = new ResourceMapper(db);
		ServiceMapper serviceMapper = new ServiceMapper(db, resourceMapper);
		TimeSlotMapper timeSlotMapper = new TimeSlotMapper(db);
		HealthcareProfessionalMapper hcpMapper = new HealthcareProfessionalMapper(db, specialtyMapper, timeSlotMapper);
		PatientMapper patientMapper = new PatientMapper(db);
		StaffMapper staffMapper = new StaffMapper(db);
		ReferralMapper referralMapper = new ReferralMapper(db, patientMapper, hcpMapper, specialtyMapper);

		specialtyList = new SpecialtyList(specialtyMapper);
		serviceList = new ServiceList(serviceMapper);
		staffList = new StaffList(staffMapper, hcpMapper);
		patientList = new PatientList(patientMapper);
		referralList = new ReferralList(referralMapper);
		AppointmentMapper appointmentMapper = new AppointmentMapper(db, patientMapper, hcpMapper, serviceMapper,
				timeSlotMapper, referralMapper, staffMapper, resourceMapper);
		appointmentList = new AppointmentList(appointmentMapper, timeSlotMapper);
		resourceList = new ResourceList(resourceMapper);
		waitList = new Waitlist(new WaitlistEntryMapper(db, patientMapper, serviceMapper, hcpMapper,
				specialtyMapper, timeSlotMapper, appointmentMapper));

		seedService(1, "General consultation", 30, false);
		seedService(2, "Follow-up visit", 15, false);
		seedService(3, "Specialist consultation", 60, true);
		seedService(4, "Extended consultation", 45, false);

		// default resources, only when the database has none yet
		if (resourceList.getResources().isEmpty()) {
			seedResources();
		}
	}

	private void seedResources() {
		Room room101 = new Room("Room 101", "101");
		Room room102 = new Room("Room 102", "102");
		Equipment ecg = new Equipment("ECG machine", EquipmentType.Diagnostic);
		StaffResourceRole nurse = new StaffResourceRole("Nurse", "Registered Nurse");
		for (Resource r : new Resource[] { room101, room102, ecg, nurse }) {
			resourceList.addResource(r);
		}
		serviceList.findService(1).addRequiredResource(room101);
		serviceList.findService(2).addRequiredResource(room101);
		serviceList.findService(4).addRequiredResource(room101);
		serviceList.findService(4).addRequiredResource(ecg);
		serviceList.findService(3).addRequiredResource(room102);
		serviceList.findService(3).addRequiredResource(nurse);
		for (MedicalService service : serviceList.getServices()) {
			serviceList.updateService(service);
		}
	}

	private void seedService(int id, String name, int duration, boolean referral) {
		if (serviceList.findService(id) == null) {
			serviceList.addService(new MedicalService(id, name, duration, referral));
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

	public AppointmentList getAppointmentList() {
		return appointmentList;
	}

	public ResourceList getResourceList() {
		return resourceList;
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
			for (HealthcareProfessional professional : staffList.getProfessionals()) {
				// every slot, booked ones included
				for (TimeSlot slot : professional.getAvailability().getTimeSlots()) {
					writer.println(String.join(",", professional.getFirstName(), professional.getLastName(),
							professional.getTitle(), professional.getSpecialty().getName(), slot.getDate().toString(),
							slot.getStartTime().toString(), slot.getEndTime().toString()));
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

		return staffList.findAvailableProfessional(specialty, range);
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

	// UC-21 Create Availability: returns the number of time slots created
	public int createAvailability(HealthcareProfessional hcp, LocalDate startDate, LocalDate endDate,
			LocalTime startTime, LocalTime endTime, RepetitionPattern pattern, int duration) {
		int created = hcp.getAvailability().createAvailability(startDate, endDate, startTime, endTime, pattern,
				duration);
		staffList.updateProfessional(hcp); // persist the new slots
		return created;
	}

	public Appointment requestAppointment(Patient patient, HealthcareProfessional hcp,
			MedicalService medicalService, TimeSlot timeSlot) {
		Referral referral = null;
		if (medicalService.requiresReferral()) {
			referral = referralList.findReferral(patient, hcp, medicalService);
			if (referral == null) {
				throw new IllegalStateException("Referral needed but missing.");
			}
		}
		Appointment appointment = appointmentList.createAppointment(patient, hcp, medicalService, timeSlot);
		appointment.setReferral(referral);
		if (currentUser instanceof AdministrativeStaff) {
			appointment.setBookedBy((AdministrativeStaff) currentUser);
		}
		appointmentList.updateAppointment(appointment); // persist referral and bookedBy
		return appointment;
	}

	// Cancel an appointment; returns the waitlist entries eligible for the freed
	// slot, best first
	public List<WaitlistEntry> cancelAppointment(int appointmentId) {
		TimeSlot freed = appointmentList.cancelAppointment(appointmentId);
		return waitList.findEligible(freed);
	}

	public Appointment closeAppointment(int appointmentId, String notes) {
		Appointment appointment = appointmentList.findAppointment(appointmentId);
		if (appointment == null) {
			throw new IllegalArgumentException("appointment not found");
		}
		if (appointment.getStatus() != AppointmentStatus.Booked) {
			throw new IllegalStateException("only a booked appointment can be closed");
		}
		appointment.setAdditionalNotes(notes);
		appointmentList.updateAppointment(appointment);
		return appointment;
	}

	// Waitlist
	public WaitlistEntry addToWaitlist(int patientId, LocalDate preferredStartDate, LocalDate preferredEndDate,
			ReferralType referralType, String description, int serviceId, Integer professionalId,
			Specialty specialty) {
		Patient patient = patientList.findPatientById(patientId);
		if (patient == null) {
			throw new IllegalArgumentException("patient not found");
		}
		MedicalService service = serviceList.findService(serviceId);
		if (service == null) {
			throw new IllegalArgumentException("service not found");
		}
		HealthcareProfessional hcp = null;
		if (professionalId != null) {
			hcp = staffList.findProfessionalById(professionalId);
			if (hcp == null) {
				throw new IllegalArgumentException("professional not found");
			}
		}
		// the entry stores the specialty's id, so use the saved one (or save it, like the CSV import)
		if (specialty != null) {
			Specialty saved = specialtyList.findSpecialty(specialty.getName());
			if (saved == null) {
				specialtyList.addSpecialty(specialty);
			} else {
				specialty = saved;
			}
		}
		return waitList.createEntry(patient, service, preferredStartDate, preferredEndDate, referralType,
				description, hcp, specialty);
	}

	public List<WaitlistEntry> identifyEligibleWaitlistedPatients(TimeSlot slot) {
		return waitList.findEligible(slot);
	}

	public AppointmentOffer createAppointmentOffer(int entryId, TimeSlot slot) {
		WaitlistEntry entry = waitList.findEntry(entryId);
		if (entry == null) {
			throw new IllegalArgumentException("waitlist entry not found");
		}
		AppointmentOffer offer = entry.createOffer(slot);
		waitList.updateEntry(entry);
		return offer;
	}

	public void removeFromWaitlist(int entryId) {
		WaitlistEntry entry = waitList.findEntry(entryId);
		if (entry == null) {
			throw new IllegalArgumentException("waitlist entry not found");
		}
		waitList.removeEntry(entry);
	}

	public void changeWaitlistPriority(int entryId, Priority priority) {
		WaitlistEntry entry = waitList.findEntry(entryId);
		if (entry == null) {
			throw new IllegalArgumentException("waitlist entry not found");
		}
		if (entry.getStatus() != WaitlistStatus.Waiting) {
			throw new IllegalStateException("only a waiting entry can change priority");
		}
		entry.setPriority(priority);
		waitList.updateEntry(entry);
	}

	// Accepted books the offered slot for the entry's patient and fulfils the entry
	public void recordOfferResponse(int offerId, OfferStatus response) {
		AppointmentOffer offer = waitList.findOffer(offerId);
		if (offer == null) {
			throw new IllegalArgumentException("offer not found");
		}
		if (offer.getStatus() != OfferStatus.Pending) {
			throw new IllegalStateException("offer already answered");
		}
		if (response != OfferStatus.Accepted && response != OfferStatus.Declined) {
			throw new IllegalArgumentException("response must be Accepted or Declined");
		}
		if (response == OfferStatus.Accepted) {
			WaitlistEntry entry = offer.getEntry();
			Appointment appointment = requestAppointment(entry.getPatient(), offer.getSlot().getProfessional(),
					entry.getService(), offer.getSlot());
			offer.setAppointment(appointment);
			offer.setStatus(OfferStatus.Accepted);
			entry.setStatus(WaitlistStatus.Fulfilled);
		} else {
			offer.setStatus(OfferStatus.Declined);
		}
		waitList.updateEntry(offer.getEntry());
	}

	// Resources
	// Required resources of the appointment's service that are free for its slot
	// and not yet allocated
	public List<Resource> getAvailableResources(int appointmentId) {
		Appointment appointment = appointmentList.findAppointment(appointmentId);
		if (appointment == null) {
			throw new IllegalArgumentException("appointment not found");
		}
		List<Resource> available = new ArrayList<>();
		for (Resource r : appointment.getService().getRequiredResources()) {
			if (!appointment.getResources().contains(r) && r.isAvailableFor(appointment.getSlot())) {
				available.add(r);
			}
		}
		return available;
	}

	public void allocateResource(int appointmentId, int resourceId) {
		Appointment appointment = appointmentList.findAppointment(appointmentId);
		if (appointment == null) {
			throw new IllegalArgumentException("appointment not found");
		}
		Resource resource = resourceList.findResource(resourceId);
		if (resource == null) {
			throw new IllegalArgumentException("resource not found");
		}
		appointment.allocateResource(resource);
		appointmentList.updateAppointment(appointment);
	}

	// Export Appointments to iCalendar (ICalGateway wraps iCal4j)
	public int exportAppointments(HealthcareProfessional hcp, LocalDate startDate, String fileName)
			throws IOException {
		List<Appointment> appointments = appointmentList.findByProfessional(hcp, startDate);
		new ICalGateway().exportProfessionalCalendar(appointments, fileName);
		return appointments.size();
	}

	public int exportAppointments(Patient patient, LocalDate startDate, String fileName) throws IOException {
		List<Appointment> appointments = appointmentList.findByPatient(patient, startDate);
		new ICalGateway().exportPatientCalendar(appointments, fileName);
		return appointments.size();
	}

	public int exportAppointments(ReferralType type, LocalDate startDate, String fileName) throws IOException {
		List<Appointment> appointments = appointmentList.findByReferralType(type, startDate);
		new ICalGateway().exportReferralCalendar(appointments, fileName);
		return appointments.size();
	}
}