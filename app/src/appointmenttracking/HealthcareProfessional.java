package appointmenttracking;

public class HealthcareProfessional extends User {

	private String firstName;
	private String lastName;
	private boolean external;
	private String title;
	private Availability availability;
	private Specialty specialty;

	public HealthcareProfessional(String password, String firstName, String lastName, String title,
			boolean external, Specialty specialty) {
		super(password, firstName, lastName);
		this.firstName = firstName;
		this.lastName = lastName;
		this.title = title;
		this.external = external;
		this.availability = new Availability();
		this.specialty = specialty;
	}

	public Availability getAvailability() {
		return availability;
	}

	public Specialty getSpecialty() {
		return specialty;
	}

	public boolean isExternal() {
		return external;
	}

	public String getTitle() {
		return title;
	}

	public String getFullName() {
		return firstName + " " + lastName;
	}
}
