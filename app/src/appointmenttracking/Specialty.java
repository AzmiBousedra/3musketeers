package appointmenttracking;

public class Specialty {

	private static int nextId = 1;

	private int specialtyId;
	private String name;

	public Specialty(String name) {
		this.specialtyId = nextId++;
		this.name = name;
	}

	public int getSpecialtyId() {
		return specialtyId;
	}

	public String getName() {
		return name;
	}

	public boolean sameAs(Specialty other) {
		return other != null && name.equalsIgnoreCase(other.name);
	}
}
