package appointmenttracking;

import java.io.IOException;
import java.time.DateTimeException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Stream;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.DayOfWeek;
import java.util.EnumSet;
import java.util.Set;

import appointmenttracking.types.OfferStatus;
import appointmenttracking.types.Priority;
import appointmenttracking.types.ReferralType;

public class Main {

	static final String DATA_DIR = Files.isDirectory(Path.of("data")) ? "data/" : "app/data/";

	public static void main(String[] args) {
		Console console = new Console(DATA_DIR + "clinic.db");
		Scanner in = new Scanner(System.in);

		while (true) {
			System.out.println();
			System.out.println("=== Appointment Tracking System ===");
			System.out.println("1. Book an appointment");
			System.out.println("2. Search for availability");
			System.out.println("3. Make availability");
			System.out.println("4. Import availabilities from CSV");
			System.out.println("5. Export availabilities to CSV");
			System.out.println("6. Cancel an appointment");
			System.out.println("7. Close an appointment");
			System.out.println("8. Add a patient to the waiting list");
			System.out.println("9. Record an offer response");
			System.out.println("10. Change waiting list priority");
			System.out.println("11. Remove a patient from the waiting list");
			System.out.println("12. Allocate resources to an appointment");
			System.out.println("13. Export appointments to iCalendar");
			System.out.println("0. Exit");
			System.out.print("Choice: ");
			if (!in.hasNextLine()) {
				return;
			}
			String choice = in.nextLine().trim();

			try {
				switch (choice) {
					case "1": { // UC-01 Book Appointment
						System.out.print("Enter RAMQ or insurance number: ");
						Patient found = console.searchPatient(in.nextLine().trim());
						if (found == null) {
							System.out.print("Patient not found. Register a new patient? (y/n): ");
							if (!in.nextLine().trim().equalsIgnoreCase("y")) {
								break;
							}
							System.out.print("First name: ");
							String firstName = in.nextLine().trim();
							System.out.print("Last name: ");
							String lastName = in.nextLine().trim();
							System.out.print("Date of birth (YYYY-MM-DD): ");
							LocalDate dateOfBirth = LocalDate.parse(in.nextLine().trim());
							System.out.print("Telephone: ");
							String phone = in.nextLine().trim();
							System.out.print("RAMQ number (blank if none): ");
							String ramq = blankToNull(in.nextLine());
							System.out.print("Insurance provider (blank if none): ");
							String insuranceProvider = blankToNull(in.nextLine());
							System.out.print("Insurance number (blank if none): ");
							String insuranceNumber = blankToNull(in.nextLine());
							found = console.registerPatient(firstName, lastName, dateOfBirth, phone, ramq,
									insuranceProvider, insuranceNumber);
							System.out.println("Patient registered.");
						}
						System.out.println("Patient found: ID=" + found.getId() + " (" + found.getFirstName() + " "
								+ found.getLastName() + ")");

						System.out.print("Enter patient ID to select: ");
						Patient patient = console.selectPatient(in.nextLine().trim());
						if (patient == null) {
							System.out.println("Invalid patient ID.");
							break;
						}

						System.out.print("Enter specialty: ");
						Specialty specialty = new Specialty(in.nextLine().trim());
						System.out.print("Start date (YYYY-MM-DD): ");
						LocalDate start = LocalDate.parse(in.nextLine().trim());
						System.out.print("End date (YYYY-MM-DD): ");
						LocalDate end = LocalDate.parse(in.nextLine().trim());

						AvailabilityRange dateRange = new AvailabilityRange(start, end);
						List<HealthcareProfessional> professionals = console.searchProfessionals(specialty, dateRange);
						if (professionals.isEmpty()) {
							System.out.println("No professionals available.");
							break;
						}

						for (int i = 0; i < professionals.size(); i++) {
							HealthcareProfessional p = professionals.get(i);
							System.out.println(
									"[" + i + "] " + p.getFullName() + " (ID: " + p.getId() + ")");
						}
						System.out.print("Select professional index: ");
						HealthcareProfessional hcp = professionals.get(Integer.parseInt(in.nextLine().trim()));

						List<TimeSlot> slots = console.getAvailableSlots(hcp, dateRange);
						if (slots.isEmpty()) {
							System.out.println("No slots available.");
							break;
						}
						for (int i = 0; i < slots.size(); i++) {
							TimeSlot s = slots.get(i);
							System.out.println(
									"[" + i + "] " + s.getDate() + " " + s.getStartTime() + " - " + s.getEndTime());
						}
						System.out.print("Select slot index: ");
						TimeSlot timeSlot = slots.get(Integer.parseInt(in.nextLine().trim()));

						System.out.println("Services:");
						for (MedicalService s : console.getServiceList().getServices()) {
							System.out.println("  " + s.getServiceId() + ". " + s.getName() + " (" + s.getDuration()
									+ " min" + (s.requiresReferral() ? ", referral required" : "") + ")");
						}
						System.out.print("Enter service ID: ");
						int serviceId = Integer.parseInt(in.nextLine().trim());
						MedicalService medicalService = console.getServiceList().findService(serviceId);
						if (medicalService == null) {
							System.out.println("Service not found.");
							break;
						}

						Appointment appointment = console.requestAppointment(patient, hcp, medicalService, timeSlot);
						System.out.println("Appointment booked: " + appointment);
						break;
					}
					case "2": { // UC-20 Search Availability
						System.out.print("Enter specialty: ");
						String specialtyName = in.nextLine().trim();

						System.out.print("Start date (YYYY-MM-DD): ");
						LocalDate startDate = LocalDate.parse(in.nextLine().trim());

						System.out.print("End date (YYYY-MM-DD): ");
						LocalDate endDate = LocalDate.parse(in.nextLine().trim());

						if (startDate.isAfter(endDate)) {
							System.out.println("Invalid date range.");
							break;
						}

						Specialty specialty = new Specialty(specialtyName);
						AvailabilityRange range = new AvailabilityRange(startDate, endDate);

						List<HealthcareProfessional> professionals = console.searchProfessionals(specialty, range);

						if (professionals.isEmpty()) {
							System.out.println("No available professionals found.");
							break;
						}

						for (HealthcareProfessional professional : professionals) {
							System.out.println(
									professional.getFullName() + " (ID: " + professional.getId() + ")");

							for (TimeSlot slot : console.getAvailableSlots(professional, range)) {
								System.out.println(
										"  " + slot.getDate() + " " + slot.getStartTime() + " - " + slot.getEndTime());
							}
						}
						break;
					}

					case "3": { // UC-21 Create Availability

						if (console.getStaffList().getProfessionals().isEmpty()) {
							System.out.println("No healthcare professionals found.Please Import CSV first");
							break;
						}
						System.out.println("Healthcare Professionals:");

						for (HealthcareProfessional p : console.getStaffList().getProfessionals()) {
							System.out.println(p.getId() + ". " + p.getFullName() + " ("
									+ p.getSpecialty().getName() + ")");
						}
						System.out.print("Enter professional ID: ");
						int professionalId = Integer.parseInt(in.nextLine().trim());

						HealthcareProfessional professional = console.getStaffList()
								.findProfessionalById(professionalId);

						if (professional == null) {
							System.out.println("Professional not found.");
							break;
						}

						System.out.print("Start date (YYYY-MM-DD): ");
						LocalDate startDate = LocalDate.parse(in.nextLine().trim());

						System.out.print("End date (YYYY-MM-DD): ");
						LocalDate endDate = LocalDate.parse(in.nextLine().trim());

						System.out.print("Weekdays (ex: TUESDAY,WEDNESDAY): ");
						String[] days = in.nextLine().split(",");

						Set<DayOfWeek> selectedDays = EnumSet.noneOf(DayOfWeek.class);
						for (String day : days) {
							selectedDays.add(DayOfWeek.valueOf(day.trim().toUpperCase()));
						}

						System.out.print("Start time (ex: 09:00): ");
						LocalTime startTime = LocalTime.parse(in.nextLine().trim());

						System.out.print("End time (ex: 12:00): ");
						LocalTime endTime = LocalTime.parse(in.nextLine().trim());

						System.out.print("Slot length in minutes (ex: 30): ");
						int duration = Integer.parseInt(in.nextLine().trim());

						int created = console.createAvailability(professional, startDate, endDate, startTime, endTime,
								RepetitionPattern.weekly(selectedDays), duration);

						System.out.println(created + " time slot(s) created.");
						break;
					}
					case "4": { // UC-22 Import Data from CSV
						List<Path> files;
						try (Stream<Path> listing = Files.list(Path.of(DATA_DIR))) {
							files = listing.filter(p -> p.toString().toLowerCase().endsWith(".csv")).sorted().toList();
						}
						if (files.isEmpty()) {
							System.out.println("No CSV files found in " + DATA_DIR);
							break;
						}
						System.out.println("CSV files in " + DATA_DIR + ":");
						for (int i = 0; i < files.size(); i++) {
							System.out.println("  " + (i + 1) + ". " + files.get(i).getFileName());
						}
						System.out.print("Pick a file (1-" + files.size() + "): ");
						int pick;
						try {
							pick = Integer.parseInt(in.nextLine().trim());
						} catch (NumberFormatException e) {
							pick = 0;
						}
						if (pick < 1 || pick > files.size()) {
							System.out.println("Invalid file number.");
							break;
						}
						int count = console.importAvailabilities(files.get(pick - 1).toString());
						System.out.println(
								count + " time slot(s) imported from " + files.get(pick - 1).getFileName() + ".");
						break;
					}
					case "5": { // UC-23 Export Availabilities to CSV
						System.out.print("Name of the export file (e.g. exporttest.csv): ");
						String name = in.nextLine().trim();
						if (name.isEmpty()) {
							System.out.println("No file name given.");
							break;
						}
						name = Path.of(name).getFileName().toString();
						if (!name.toLowerCase().endsWith(".csv")) {
							name += ".csv";
						}
						Path target = Path.of(DATA_DIR, name);
						if (Files.exists(target)) {
							System.out.print(name + " already exists. Overwrite? (y/n): ");
							if (!in.nextLine().trim().equalsIgnoreCase("y")) {
								System.out.println("Export cancelled.");
								break;
							}
						}
						int count = console.exportAvailabilities(target.toString());
						System.out.println(count + " time slot(s) exported to " + target + ".");
						break;
					}
					case "6": { // Cancel Appointment, then UC-25 / UC-26 for the freed slot
						System.out.print("Appointment ID: ");
						int appointmentId = Integer.parseInt(in.nextLine().trim());
						List<WaitlistEntry> eligible = console.cancelAppointment(appointmentId);
						System.out.println("Appointment canceled.");
						if (eligible.isEmpty()) {
							System.out.println("No waitlisted patient matches the freed slot.");
							break;
						}
						System.out.println("Eligible waitlisted patients (best first):");
						for (WaitlistEntry e : eligible) {
							System.out.println("  Entry " + e.getEntryId() + ": " + e.getPatient().getFirstName() + " "
									+ e.getPatient().getLastName() + " (" + e.getPriority() + ")");
						}
						System.out.print("Entry ID to offer the slot to (blank to skip): ");
						String entryId = in.nextLine().trim();
						if (!entryId.isEmpty()) {
							TimeSlot freed = console.getAppointmentList().findAppointment(appointmentId).getSlot();
							AppointmentOffer offer = console.createAppointmentOffer(Integer.parseInt(entryId), freed);
							System.out.println("Offer " + offer.getOfferId()
									+ " created. Call the patient, then record the answer with option 9.");
						}
						break;
					}
					case "7": { // Close Appointment
						System.out.print("Appointment ID: ");
						int appointmentId = Integer.parseInt(in.nextLine().trim());
						System.out.print("Notes: ");
						Appointment closed = console.closeAppointment(appointmentId, in.nextLine().trim());
						System.out.println("Appointment closed: " + closed);
						break;
					}
					case "8": { // UC-24 Add Patient to Waiting List
						System.out.print("Patient ID: ");
						int patientId = Integer.parseInt(in.nextLine().trim());
						for (MedicalService s : console.getServiceList().getServices()) {
							System.out.println("  " + s.getServiceId() + ". " + s.getName() + " (" + s.getDuration() + " min)");
						}
						System.out.print("Service ID: ");
						int serviceId = Integer.parseInt(in.nextLine().trim());
						System.out.print("Preferred professional ID (blank if none): ");
						String professionalId = blankToNull(in.nextLine());
						System.out.print("Preferred specialty (blank if none): ");
						String specialty = blankToNull(in.nextLine());
						System.out.print("Preferred start date YYYY-MM-DD (blank if none): ");
						String start = blankToNull(in.nextLine());
						System.out.print("Preferred end date YYYY-MM-DD (blank if none): ");
						String end = blankToNull(in.nextLine());
						System.out.print("Specialist referral? (y/n): ");
						ReferralType referralType = in.nextLine().trim().equalsIgnoreCase("y")
								? ReferralType.SpecialistReferral
								: ReferralType.None;
						System.out.print("Description: ");
						String description = in.nextLine().trim();

						WaitlistEntry entry = console.addToWaitlist(patientId,
								start == null ? null : LocalDate.parse(start), end == null ? null : LocalDate.parse(end),
								referralType, description, serviceId,
								professionalId == null ? null : Integer.valueOf(professionalId),
								specialty == null ? null : new Specialty(specialty));
						System.out.println("Added to the waiting list (entry ID " + entry.getEntryId() + ").");
						break;
					}
					case "9": { // UC-26 Offer Appointment: record the patient's answer
						System.out.print("Offer ID: ");
						int offerId = Integer.parseInt(in.nextLine().trim());
						System.out.print("Did the patient accept? (y/n): ");
						boolean accepted = in.nextLine().trim().equalsIgnoreCase("y");
						console.recordOfferResponse(offerId, accepted ? OfferStatus.Accepted : OfferStatus.Declined);
						System.out.println(accepted ? "Offer accepted, appointment booked." : "Offer recorded as declined.");
						break;
					}
					case "10": {
						System.out.print("Entry ID: ");
						int entryId = Integer.parseInt(in.nextLine().trim());
						System.out.print("Urgent? (y/n): ");
						Priority priority = in.nextLine().trim().equalsIgnoreCase("y") ? Priority.Urgent : Priority.Normal;
						console.changeWaitlistPriority(entryId, priority);
						System.out.println("Priority set to " + priority + ".");
						break;
					}
					case "11": {
						System.out.print("Entry ID: ");
						console.removeFromWaitlist(Integer.parseInt(in.nextLine().trim()));
						System.out.println("Removed from the waiting list.");
						break;
					}
					case "12": { // UC-29 Allocate Resources, one required resource at a time
						System.out.print("Appointment ID: ");
						int appointmentId = Integer.parseInt(in.nextLine().trim());
						while (true) {
							List<Resource> available = console.getAvailableResources(appointmentId);
							if (available.isEmpty()) {
								System.out.println("No more free required resources for this appointment.");
								break;
							}
							for (Resource r : available) {
								System.out.println("  " + r.getResourceId() + ". " + r.getName());
							}
							System.out.print("Resource ID to allocate (blank to stop): ");
							String pick = in.nextLine().trim();
							if (pick.isEmpty()) {
								break;
							}
							console.allocateResource(appointmentId, Integer.parseInt(pick));
							System.out.println("Resource allocated.");
						}
						break;
					}
					case "13": { // Export Appointments to iCalendar
						System.out.print("Export for 1. a professional, 2. a patient, 3. a referral type: ");
						String kind = in.nextLine().trim();
						System.out.print("From date YYYY-MM-DD (blank for today): ");
						String from = blankToNull(in.nextLine());
						LocalDate startDate = from == null ? null : LocalDate.parse(from);
						System.out.print("File name (e.g. calendar.ics): ");
						String name = in.nextLine().trim();
						if (name.isEmpty()) {
							System.out.println("No file name given.");
							break;
						}
						name = Path.of(name).getFileName().toString();
						if (!name.toLowerCase().endsWith(".ics")) {
							name += ".ics";
						}
						String target = Path.of(DATA_DIR, name).toString();

						int count;
						if (kind.equals("1")) {
							System.out.print("Professional ID: ");
							HealthcareProfessional hcp = console.getStaffList()
									.findProfessionalById(Integer.parseInt(in.nextLine().trim()));
							if (hcp == null) {
								System.out.println("Professional not found.");
								break;
							}
							count = console.exportAppointments(hcp, startDate, target);
						} else if (kind.equals("2")) {
							System.out.print("Patient ID: ");
							Patient patient = console.selectPatient(in.nextLine());
							if (patient == null) {
								System.out.println("Patient not found.");
								break;
							}
							count = console.exportAppointments(patient, startDate, target);
						} else if (kind.equals("3")) {
							System.out.print("Specialist referral? (y/n): ");
							count = console.exportAppointments(in.nextLine().trim().equalsIgnoreCase("y")
									? ReferralType.SpecialistReferral
									: ReferralType.None, startDate, target);
						} else {
							System.out.println("Invalid choice.");
							break;
						}
						System.out.println(count + " appointment(s) exported to " + target + ".");
						break;
					}
					case "0":
						System.out.println("Goodbye.");
						return;
					default:
						System.out.println("Invalid choice.");
				}
			} catch (IOException e) {
				System.out.println("File error (" + e.getClass().getSimpleName() + "): " + e.getMessage());
			} catch (IllegalArgumentException e) {
				System.out.println("Invalid input: " + e.getMessage());
			} catch (DateTimeException e) {
				System.out.println("Invalid date or time: " + e.getMessage());
			} catch (IndexOutOfBoundsException e) {
				System.out.println("Invalid selection: that number is not in the list.");
			} catch (RuntimeException e) { // e.g. missing referral or slot already booked; keep the program running
				System.out.println("Error: " + e.getMessage());
			}
		}
	}

	private static String blankToNull(String value) {
		return value.isBlank() ? null : value.trim();
	}
}
