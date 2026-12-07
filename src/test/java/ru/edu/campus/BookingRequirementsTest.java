package ru.edu.campus;

import org.junit.jupiter.api.Test;
import ru.edu.campus.data.DemoData;
import ru.edu.campus.external.LegacyTimetableApi;
import ru.edu.campus.external.ModernTimetableApi;
import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.EventType;
import ru.edu.campus.model.Room;
import ru.edu.campus.model.RoomType;
import ru.edu.campus.selection.RoomSelectionPolicies;
import ru.edu.campus.service.BookingService;
import ru.edu.campus.timetable.LegacyTimetableAdapter;
import ru.edu.campus.timetable.ModernTimetableAdapter;
import ru.edu.campus.timetable.Timetable;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BookingRequirementsTest {
    private static final LocalDate DATE = LocalDate.of(2026, 12, 1);
    private static final Timetable LEGACY = new LegacyTimetableAdapter(new LegacyTimetableApi());
    private static final Timetable MODERN = new ModernTimetableAdapter(new ModernTimetableApi());

    @Test
    void hybridSelectsSmallestSuitableRoom() {
        var rooms = new ArrayList<>(List.of(
            new Room("TOO_SMALL", RoomType.LECTURE_HALL, 24, true, true),
            new Room("NO_PROJECTOR", RoomType.LECTURE_HALL, 25, false, true),
            new Room("NO_VIDEO", RoomType.LECTURE_HALL, 26, true, false),
            new Room("COMPUTER_LAB", RoomType.COMPUTER_LAB, 27, true, true)
        ));
        rooms.addAll(DemoData.rooms());
        var service = new BookingService(rooms, LEGACY, RoomSelectionPolicies.standard());
        assertEquals("A101", service.book(request(EventType.HYBRID, "11:00", "12:00")).room().id());
    }

    @Test
    void hybridSkipsBusyRoom() {
        var service = service(LEGACY);
        assertEquals("E201", service.book(request(EventType.HYBRID, "09:30", "10:00")).room().id());
    }

    @Test
    void providersRejectSameConflict() {
        assertBothChoose("E201", request(EventType.LECTURE, "09:30", "10:00"));
    }

    @Test
    void providersAllowAdjacentSlot() {
        assertBothChoose("A101", request(EventType.LECTURE, "10:30", "11:00"));
    }

    private static void assertBothChoose(String room, BookingRequest request) {
        assertEquals(room, service(LEGACY).book(request).room().id(), "legacy");
        assertEquals(room, service(MODERN).book(request).room().id(), "modern");
    }

    private static BookingService service(Timetable timetable) {
        return new BookingService(DemoData.rooms(), timetable, RoomSelectionPolicies.standard());
    }

    private static BookingRequest request(EventType type, String start, String end) {
        return new BookingRequest(type, 25, DATE, LocalTime.parse(start), LocalTime.parse(end), "Test Organizer");
    }
}
