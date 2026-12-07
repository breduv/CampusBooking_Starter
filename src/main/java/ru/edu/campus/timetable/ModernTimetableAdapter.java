package ru.edu.campus.timetable;

import ru.edu.campus.external.ModernTimetableApi;
import ru.edu.campus.external.ScheduleSlot;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ModernTimetableAdapter implements Timetable {
    private final ModernTimetableApi api;

    public ModernTimetableAdapter(ModernTimetableApi api) {
        this.api = api;
    }

    @Override
    public Map<String, List<BusyInterval>> busyByRoom(LocalDate date) {
        Map<String, List<BusyInterval>> occupied = new HashMap<>();
        for (ScheduleSlot slot : api.occupiedSlots(date)) {
            occupied.computeIfAbsent(slot.roomId(), roomId -> new ArrayList<>())
                .add(new BusyInterval(slot.start(), slot.end()));
        }
        return occupied;
    }
}
