package appointmenttracking;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import appointmenttracking.types.RepetitionType;

// How an availability repeats: on given days of the week, or on one day of every month.
public class RepetitionPattern {

    private RepetitionType type;
    private Set<DayOfWeek> daysOfWeek;
    private int dayOfMonth;

    private RepetitionPattern(RepetitionType type, Set<DayOfWeek> daysOfWeek, int dayOfMonth) {
        this.type = type;
        this.daysOfWeek = daysOfWeek;
        this.dayOfMonth = dayOfMonth;
    }

    public static RepetitionPattern weekly(Set<DayOfWeek> daysOfWeek) {
        if (daysOfWeek == null || daysOfWeek.isEmpty()) {
            throw new IllegalArgumentException("at least one day of the week is required");
        }
        return new RepetitionPattern(RepetitionType.Weekly, EnumSet.copyOf(daysOfWeek), 0);
    }

    public static RepetitionPattern monthly(int dayOfMonth) {
        if (dayOfMonth < 1 || dayOfMonth > 31) {
            throw new IllegalArgumentException("day of month must be between 1 and 31");
        }
        return new RepetitionPattern(RepetitionType.Monthly, EnumSet.noneOf(DayOfWeek.class), dayOfMonth);
    }

    public RepetitionType getType() {
        return type;
    }

    public Set<DayOfWeek> getDaysOfWeek() {
        return Collections.unmodifiableSet(daysOfWeek);
    }

    public int getDayOfMonth() {
        return dayOfMonth;
    }

    public List<LocalDate> generateDates(AvailabilityRange range) {
        List<LocalDate> dates = new ArrayList<>();
        for (LocalDate date = range.getStartDate(); !date.isAfter(range.getEndDate()); date = date.plusDays(1)) {
            boolean matches = type == RepetitionType.Weekly ? daysOfWeek.contains(date.getDayOfWeek())
                    : date.getDayOfMonth() == dayOfMonth;
            if (matches) {
                dates.add(date);
            }
        }
        return dates;
    }
}
