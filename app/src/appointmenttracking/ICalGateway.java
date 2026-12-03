package appointmenttracking;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import appointmenttracking.types.AppointmentStatus;
import net.fortuna.ical4j.data.CalendarOutputter;
import net.fortuna.ical4j.model.Calendar;
import net.fortuna.ical4j.model.component.VEvent;
import net.fortuna.ical4j.model.property.immutable.ImmutableCalScale;
import net.fortuna.ical4j.model.property.ProdId;
import net.fortuna.ical4j.model.property.Uid;
import net.fortuna.ical4j.model.property.immutable.ImmutableVersion;

public class ICalGateway {
	public void exportProfessionalCalendar(List<Appointment> appointments,String fileName) throws IOException{
		exportCalendar(appointments,fileName);
		
	}
	public void exportPatientCalendar(List<Appointment> appointments,String fileName) throws IOException {
		exportCalendar(appointments,fileName);
	
	}
	public void exportReferralCalendar(List<Appointment> appointments,String fileName) throws IOException{
		exportCalendar(appointments,fileName);
		
	}
	
	private void exportCalendar(List<Appointment> appointments,String fileName) throws IOException{
	
		Calendar calendar = new Calendar();
		calendar.add(new ProdId("-//Appointment Tracking System//EN"));
		calendar.add(ImmutableVersion.VERSION_2_0);
		calendar.add(ImmutableCalScale.GREGORIAN);
		
		for (Appointment appointment: appointments) {
			if (appointment.getStatus() == AppointmentStatus.Cancelled) {
				continue;
			}
			TimeSlot slot = appointment.getSlot();

            LocalDateTime start = LocalDateTime.of(slot.getDate(), slot.getStartTime());

            LocalDateTime end = LocalDateTime.of(slot.getDate(), slot.getEndTime());

            VEvent event = new VEvent(start, end, "Appointment");
            event.add(new Uid(UUID.randomUUID().toString()));

            calendar.add(event);
        }

        String outputFile = fileName.endsWith(".ics") ? fileName : fileName + ".ics";

        try (var output = Files.newOutputStream(Path.of(outputFile))) {
            new CalendarOutputter().output(calendar, output);
        }
    }
}
