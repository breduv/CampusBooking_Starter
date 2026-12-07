package ru.edu.campus.timetable;

import ru.edu.campus.external.LegacyTimetableApi;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class LegacyTimetableAdapter implements Timetable {
    private final LegacyTimetableApi api;

    public LegacyTimetableAdapter(LegacyTimetableApi api) {
        this.api = api;
    }

    @Override
    public Map<String, List<BusyInterval>> busyByRoom(LocalDate date) {
        Map<String, List<BusyInterval>> occupied = new HashMap<>();
        api.loadBusyHours(date.toString()).forEach((roomId, text) -> {
            List<BusyInterval> intervals = new ArrayList<>();
            for (String interval : text.split(";")) {
                if (interval.isBlank()) continue;
                String[] times = interval.split("-", 2);
                intervals.add(new BusyInterval(
                    LocalTime.parse(times[0].trim()), LocalTime.parse(times[1].trim())));
            }
            occupied.put(roomId, intervals);
        });
        return occupied;
    }
}
