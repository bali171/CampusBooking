package ru.edu.campus.service.timetable;

import java.time.LocalTime;
import java.util.Objects;

public record TimeInterval(LocalTime start, LocalTime end) {
    public TimeInterval {
        Objects.requireNonNull(start, "start must not be null");
        Objects.requireNonNull(end, "end must not be null");
        if (!start.isBefore(end)) {
            throw new IllegalArgumentException("start must be before end");
        }
    }

    public boolean overlaps(TimeInterval other) {
        return start.isBefore(other.end) && other.start.isBefore(end);
    }
}