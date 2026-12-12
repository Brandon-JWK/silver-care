package models;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;

public record BookingSchedule(LocalDate date, LocalTime time, String remarks) {
    public static final ZoneId SINGAPORE = ZoneId.of("Asia/Singapore");

    public static BookingSchedule parse(String dateText, String timeText, String remarks, Clock clock) {
        if (remarks.length() > 255) {
            throw new IllegalArgumentException("Keep remarks to 255 characters or fewer.");
        }
        if (dateText.isBlank() && timeText.isBlank()) {
            return new BookingSchedule(null, null, remarks);
        }
        if (dateText.isBlank() || timeText.isBlank()) {
            throw new IllegalArgumentException("Enter both a date and a time, or leave both blank.");
        }

        LocalDate date;
        LocalTime time;
        try {
            if (!dateText.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}") || !timeText.matches("[0-9]{2}:[0-9]{2}")) {
                throw new IllegalArgumentException("Enter a valid visit date and time.");
            }
            date = LocalDate.parse(dateText);
            time = LocalTime.parse(timeText);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Enter a valid visit date and time.");
        }
        if (!LocalDateTime.of(date, time).isAfter(LocalDateTime.now(clock.withZone(SINGAPORE)))) {
            throw new IllegalArgumentException("Choose a visit date and time in the future (Singapore time).");
        }
        return new BookingSchedule(date, time, remarks);
    }
}
