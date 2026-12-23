package ru.edu.campus.service.timetable;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import ru.edu.campus.external.ModernTimetableApi;
import ru.edu.campus.external.ScheduleSlot;

public final class ModernTimetableAdapter implements TimetableSource {

    private final ModernTimetableApi modernApi;

    public ModernTimetableAdapter(ModernTimetableApi modernApi) {
        this.modernApi = Objects.requireNonNull(modernApi, "modernApi must not be null");
    }

    @Override
    public List<TimeInterval> busyIntervals(String roomId, LocalDate date) {
        return modernApi.occupiedSlots(date).stream()
                .filter(slot -> slot.roomId().equals(roomId))
                .filter(slot -> slot.date().equals(date))
                .map(slot -> new TimeInterval(slot.start(), slot.end()))
                .toList();
    }
}