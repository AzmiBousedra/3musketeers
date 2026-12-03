package appointmenttracking;

public class Room extends Resource {
    private String roomNumber;

    public Room(String name, String roomNumber) {
        super(name);
        this.roomNumber = roomNumber;
    }

    public String getRoomNumber() {
        return roomNumber;
    }
}