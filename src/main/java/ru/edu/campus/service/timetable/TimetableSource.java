package ru.edu.campus.service.timetable;

import java.time.LocalDate;
import java.util.List;

public interface TimetableSource {
    List<TimeInterval> busyIntervals(String roomId, LocalDate date);
}