package view.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import model.entity.Event;
import model.entity.EventStatus;
import model.entity.Role;

/** Turns model values into the text and style names used on screen. */
public final class ViewText {

    private static final DateTimeFormatter LONG_DATE =
            DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH);

    private ViewText() {
    }

    public static String status(EventStatus status) {
        return switch (status) {
            case AVAILABLE -> "Available";
            case FULLY_BOOKED -> "Fully booked";
            case FINISHED -> "Finished";
            case CANCELLED -> "Cancelled";
        };
    }

    /** CSS class that gives each status its colour. */
    public static String statusStyle(EventStatus status) {
        return switch (status) {
            case AVAILABLE -> "status-available";
            case FULLY_BOOKED -> "status-full";
            case FINISHED -> "status-finished";
            case CANCELLED -> "status-cancelled";
        };
    }

    public static String role(Role role) {
        return switch (role) {
            case STUDENT -> "Student";
            case STAFFMEMBER -> "Staff";
            case EVENTMANAGER -> "Event Manager";
        };
    }

    public static String seats(Event event) {
        return event.getAvailableSeats() + " of " + event.getCapacity() + " seats available";
    }

    /** Share of the seats that are taken, from 0 to 1. */
    public static double takenShare(Event event) {
        if (event.getCapacity() <= 0) {
            return 0;
        }
        return (double) (event.getCapacity() - event.getAvailableSeats()) / event.getCapacity();
    }

    /** The model stores dates as plain text, so this returns null when the text is not yyyy-MM-dd. */
    public static LocalDate parseDate(String date) {
        try {
            return date == null ? null : LocalDate.parse(date.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /** A readable date, or the stored text unchanged when it is not yyyy-MM-dd. */
    public static String longDate(String date) {
        LocalDate parsed = parseDate(date);
        return parsed == null ? date : parsed.format(LONG_DATE);
    }
}
