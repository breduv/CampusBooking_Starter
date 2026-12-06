package ru.edu.campus.service;

import ru.edu.campus.external.LegacyTimetableApi;
import ru.edu.campus.model.Booking;
import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.EventType;
import ru.edu.campus.model.Room;
import ru.edu.campus.model.RoomType;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Deliberately monolithic starter implementation.
 * It behaves correctly for the existing scenarios, but changing requirements is painful.
 * Students should diagnose the responsibilities themselves.
 */
public final class BookingService {
    private final List<Room> rooms;
    private final LegacyTimetableApi legacyApi;
    private final List<Booking> bookings = new ArrayList<>();
    private long nextId = 1;

    public BookingService(List<Room> rooms, LegacyTimetableApi legacyApi) {
        this.rooms = List.copyOf(rooms);
        this.legacyApi = legacyApi;
    }

    public Booking book(BookingRequest request) {
        List<Room> candidates = new ArrayList<>();
        for (Room room : rooms) {
            boolean suitable;
            if (request.type() == EventType.LECTURE) {
                suitable = room.type() == RoomType.LECTURE_HALL
                    && room.projector() && room.capacity() >= request.attendees();
            } else if (request.type() == EventType.EXAM) {
                suitable = room.type() == RoomType.LECTURE_HALL
                    && room.capacity() >= request.attendees() * 2L;
            } else if (request.type() == EventType.LAB) {
                suitable = room.type() == RoomType.COMPUTER_LAB
                    && room.capacity() >= request.attendees();
            } else {
                throw new UnsupportedOperationException("Event type not supported: " + request.type());
            }

            if (suitable && isFree(room, request)) candidates.add(room);
        }
        candidates.sort(Comparator.comparingInt(Room::capacity));
        if (candidates.isEmpty()) throw new IllegalStateException("No suitable room available");

        Booking booking = new Booking(nextId++, candidates.get(0), request);
        bookings.add(booking);
        System.out.println("[notification] Confirmed " + booking.id()
            + " for " + request.organizer());
        return booking;
    }

    public boolean cancel(long bookingId) {
        for (int i = 0; i < bookings.size(); i++) {
            if (bookings.get(i).id() == bookingId) {
                Booking removed = bookings.remove(i);
                System.out.println("[notification] Cancelled " + removed.id());
                return true;
            }
        }
        return false;
    }

    public List<Booking> allBookings() {
        return List.copyOf(bookings);
    }

    private boolean isFree(Room room, BookingRequest request) {
        // Legacy vendor returns text, but the service knows its format and parses it here.
        Map<String, String> occupied = legacyApi.loadBusyHours(request.date().toString());
        String text = occupied.getOrDefault(room.id(), "");
        if (!text.isBlank()) {
            for (String interval : text.split(";")) {
                String[] parts = interval.trim().split("-");
                LocalTime start = LocalTime.parse(parts[0]);
                LocalTime end = LocalTime.parse(parts[1]);
                if (overlap(request.start(), request.end(), start, end)) return false;
            }
        }
        for (Booking current : bookings) {
            if (current.room().id().equals(room.id())
                    && current.request().date().equals(request.date())
                    && overlap(request.start(), request.end(),
                               current.request().start(), current.request().end())) {
                return false;
            }
        }
        return true;
    }

    private boolean overlap(LocalTime firstStart, LocalTime firstEnd,
                            LocalTime secondStart, LocalTime secondEnd) {
        // Intervals are half-open: [start, end). Adjacent events do not collide.
        return firstStart.isBefore(secondEnd) && secondStart.isBefore(firstEnd);
    }
}
