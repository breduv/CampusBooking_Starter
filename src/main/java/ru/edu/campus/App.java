package ru.edu.campus;

import ru.edu.campus.data.DemoData;
import ru.edu.campus.external.LegacyTimetableApi;
import ru.edu.campus.external.ModernTimetableApi;
import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.EventType;
import ru.edu.campus.selection.RoomSelectionPolicies;
import ru.edu.campus.service.BookingService;
import ru.edu.campus.service.ReceiptFormatter;
import ru.edu.campus.timetable.LegacyTimetableAdapter;
import ru.edu.campus.timetable.ModernTimetableAdapter;
import ru.edu.campus.timetable.Timetable;

import java.time.LocalDate;
import java.time.LocalTime;

public final class App {
    public static void main(String[] args) {
        String source = args.length == 0 ? "legacy" : args[0];
        if (args.length > 1 || (!source.equals("legacy") && !source.equals("modern"))) {
            System.err.println("Usage: java -cp target/classes ru.edu.campus.App [legacy|modern]");
            System.exit(2);
            return;
        }

        Timetable timetable = source.equals("legacy")
            ? new LegacyTimetableAdapter(new LegacyTimetableApi())
            : new ModernTimetableAdapter(new ModernTimetableApi());
        var rooms = DemoData.rooms();
        var policies = RoomSelectionPolicies.standard();
        BookingService bookingService = new BookingService(rooms, timetable, policies);
        ReceiptFormatter formatter = new ReceiptFormatter();
        LocalDate day = LocalDate.of(2026, 12, 1);
        System.out.println("Timetable source: " + source);

        var lecture = bookingService.book(new BookingRequest(
            EventType.LECTURE, 25, day, LocalTime.of(11, 0), LocalTime.of(12, 0), "Dr. Ivanova"));
        var exam = bookingService.book(new BookingRequest(
            EventType.EXAM, 21, day, LocalTime.of(11, 0), LocalTime.of(12, 0), "Prof. Petrov"));
        var lab = bookingService.book(new BookingRequest(
            EventType.LAB, 16, day, LocalTime.of(12, 0), LocalTime.of(13, 0), "Assistant Kim"));

        System.out.println(formatter.format(lecture));
        System.out.println(formatter.format(exam));
        System.out.println(formatter.format(lab));

        // Use a separate booking list for the independent HYBRID examples.
        BookingService hybridDemo = new BookingService(rooms, timetable, policies);
        var hybrid = hybridDemo.book(new BookingRequest(
            EventType.HYBRID, 25, day, LocalTime.of(11, 0), LocalTime.of(12, 0), "Hybrid Lecturer"));
        var hybridWithConflict = hybridDemo.book(new BookingRequest(
            EventType.HYBRID, 25, day, LocalTime.of(9, 30), LocalTime.of(10, 0), "Hybrid Lecturer"));
        System.out.println("HYBRID | " + formatter.format(hybrid));
        System.out.println("HYBRID | " + formatter.format(hybridWithConflict));
    }
}
