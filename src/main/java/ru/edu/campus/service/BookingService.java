package ru.edu.campus.service;

import ru.edu.campus.external.LegacyTimetableApi;
import ru.edu.campus.model.Booking;
import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.EventType;
import ru.edu.campus.model.Room;
import ru.edu.campus.selection.RoomSelectionPolicies;
import ru.edu.campus.selection.RoomSelectionPolicy;
import ru.edu.campus.timetable.LegacyTimetableAdapter;
import ru.edu.campus.timetable.Timetable;
import ru.edu.campus.timetable.Timetable.BusyInterval;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public final class BookingService {
    private final List<Room> rooms;
    private final Timetable timetable;
    private final Map<EventType, RoomSelectionPolicy> policies;
    private final List<Booking> bookings = new ArrayList<>();
    private long nextId = 1;

    public BookingService(List<Room> rooms, LegacyTimetableApi legacyApi) {
        this(rooms, new LegacyTimetableAdapter(legacyApi), RoomSelectionPolicies.standard());
    }

    public BookingService(List<Room> rooms, Timetable timetable,
                          Map<EventType, RoomSelectionPolicy> policies) {
        this.rooms = List.copyOf(rooms);
        this.timetable = timetable;
        this.policies = Map.copyOf(policies);
    }

    public Booking book(BookingRequest request) {
        RoomSelectionPolicy policy = policies.get(request.type());
        if (policy == null) {
            throw new UnsupportedOperationException("Event type not supported: " + request.type());
        }

        Map<String, List<BusyInterval>> busyRooms = timetable.busyByRoom(request.date());
        List<Room> candidates = new ArrayList<>();
        for (Room room : rooms) {
            if (policy.accepts(room, request)
                    && isFree(room, request, busyRooms.getOrDefault(room.id(), List.of()))) {
                candidates.add(room);
            }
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

    private boolean isFree(Room room, BookingRequest request, List<BusyInterval> occupied) {
        for (BusyInterval interval : occupied) {
            if (overlap(request.start(), request.end(), interval.start(), interval.end())) return false;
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
