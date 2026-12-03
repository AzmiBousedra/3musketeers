package appointmenttracking;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import appointmenttracking.types.AppointmentStatus;

public abstract class Resource {
    private static int nextId = 1;

    private int resourceId;
    private String name;
    private List<Appointment> appointments = new ArrayList<>();

    protected Resource(String name) {
        this.resourceId = nextId++;
        this.name = name;
    }

    public int getResourceId() {
        return resourceId;
    }

    // used by ResourceMapper when loading a stored resource
    public void setResourceId(int resourceId) {
        this.resourceId = resourceId;
        nextId = Math.max(nextId, resourceId + 1);
    }

    public String getName() {
        return name;
    }

    public List<Appointment> getAppointments() {
        return Collections.unmodifiableList(appointments);
    }

    void addAppointment(Appointment appointment) {
        appointments.add(appointment);
    }

    public boolean isAvailableFor(TimeSlot slot) {
        for (Appointment a : appointments) {
            if (a.getStatus() == AppointmentStatus.Booked && a.getSlot().overlaps(slot)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public String toString() {
        return name;
    }
}
