package ru.edu.campus.service.timetable;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import ru.edu.campus.external.LegacyTimetableApi;

public final class LegacyTimetableAdapter implements TimetableSource {
    private final LegacyTimetableApi legacyApi;

    public LegacyTimetableAdapter(LegacyTimetableApi legacyApi) {
        this.legacyApi = Objects.requireNonNull(legacyApi, "legacyApi must not be null");
    }

    @Override
    public List<TimeInterval> busyIntervals(String roomId, LocalDate date) {
        Map<String, String> occupied = legacyApi.loadBusyHours(date.toString());
        String raw = occupied.getOrDefault(roomId, "");
        if (raw.isBlank()) {
            return List.of();
        }
        List<TimeInterval> result = new ArrayList<>();
        for (String part : raw.split(";")) {
            String trimmed = part.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String[] bounds = trimmed.split("-");
            result.add(new TimeInterval(LocalTime.parse(bounds[0].trim()), LocalTime.parse(bounds[1].trim())));
        }
        return result;
    }
}