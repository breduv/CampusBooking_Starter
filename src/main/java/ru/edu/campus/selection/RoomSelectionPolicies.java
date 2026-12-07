package ru.edu.campus.selection;

import ru.edu.campus.model.EventType;
import ru.edu.campus.model.RoomType;

import java.util.Map;

public final class RoomSelectionPolicies {
    private RoomSelectionPolicies() { }

    public static Map<EventType, RoomSelectionPolicy> standard() {
        return Map.of(
            EventType.LECTURE, (room, request) -> room.type() == RoomType.LECTURE_HALL
                && room.projector() && room.capacity() >= request.attendees(),
            EventType.EXAM, (room, request) -> room.type() == RoomType.LECTURE_HALL
                && room.capacity() >= request.attendees() * 2L,
            EventType.LAB, (room, request) -> room.type() == RoomType.COMPUTER_LAB
                && room.capacity() >= request.attendees(),
            EventType.HYBRID, (room, request) -> room.type() != RoomType.COMPUTER_LAB
                && room.projector() && room.videoSystem() && room.capacity() >= request.attendees()
        );
    }
}
