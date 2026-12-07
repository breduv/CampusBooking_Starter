package ru.edu.campus.timetable;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

public interface Timetable {
    Map<String, List<BusyInterval>> busyByRoom(LocalDate date);

    record BusyInterval(LocalTime start, LocalTime end) { }
}
