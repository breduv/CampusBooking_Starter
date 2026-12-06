package ru.edu.campus;

import ru.edu.campus.data.DemoData;
import ru.edu.campus.external.LegacyTimetableApi;
import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.EventType;
import ru.edu.campus.service.BookingService;
import ru.edu.campus.service.ReceiptFormatter;
import java.time.LocalDate;
import java.time.LocalTime;

public final class App {
    public static void main(String[] args) {
        BookingService bookingService = new BookingService(DemoData.rooms(), new LegacyTimetableApi());
        ReceiptFormatter formatter = new ReceiptFormatter();
        LocalDate day = LocalDate.of(2026, 12, 1);

        var lecture = bookingService.book(new BookingRequest(
            EventType.LECTURE, 25, day, LocalTime.of(11, 0), LocalTime.of(12, 0), "Dr. Ivanova"));
        var exam = bookingService.book(new BookingRequest(
            EventType.EXAM, 21, day, LocalTime.of(11, 0), LocalTime.of(12, 0), "Prof. Petrov"));
        var lab = bookingService.book(new BookingRequest(
            EventType.LAB, 16, day, LocalTime.of(12, 0), LocalTime.of(13, 0), "Assistant Kim"));

        System.out.println(formatter.format(lecture));
        System.out.println(formatter.format(exam));
        System.out.println(formatter.format(lab));
    }
}
