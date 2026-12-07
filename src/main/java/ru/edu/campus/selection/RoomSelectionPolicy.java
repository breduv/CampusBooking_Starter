package ru.edu.campus.selection;

import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.Room;

@FunctionalInterface
public interface RoomSelectionPolicy {
    boolean accepts(Room room, BookingRequest request);
}
