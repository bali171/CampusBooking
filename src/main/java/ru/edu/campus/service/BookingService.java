package ru.edu.campus.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import ru.edu.campus.external.LegacyTimetableApi;
import ru.edu.campus.model.Booking;
import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.EventType;
import ru.edu.campus.model.Room;
import ru.edu.campus.service.policy.ExamRoomPolicy;
import ru.edu.campus.service.policy.HybridRoomPolicy;
import ru.edu.campus.service.policy.LabRoomPolicy;
import ru.edu.campus.service.policy.LectureRoomPolicy;
import ru.edu.campus.service.policy.RoomSelectionPolicy;
import ru.edu.campus.service.timetable.LegacyTimetableAdapter;
import ru.edu.campus.service.timetable.TimeInterval;
import ru.edu.campus.service.timetable.TimetableSource;

public final class BookingService {
    private final List<Room> rooms;
    private final TimetableSource timetableSource;
    private final Map<EventType, RoomSelectionPolicy> policies;
    private final List<BookingEventListener> listeners;
    private final List<Booking> bookings = new ArrayList<>();
    private long nextId = 1;

    public BookingService(List<Room> rooms, LegacyTimetableApi legacyApi) {
        this(
            rooms,
            new LegacyTimetableAdapter(legacyApi),
            defaultPolicies(),
            List.of()
        );
    }

    public BookingService(
        List<Room> rooms,
        TimetableSource timetableSource,
        Map<EventType, RoomSelectionPolicy> policies,
        List<BookingEventListener> listeners
    ) {
        this.rooms = List.copyOf(Objects.requireNonNull(rooms, "rooms must not be null"));
        this.timetableSource = Objects.requireNonNull(timetableSource, "timetableSource must not be null");
        this.policies = Map.copyOf(Objects.requireNonNull(policies, "policies must not be null"));
        this.listeners = List.copyOf(Objects.requireNonNull(listeners, "listeners must not be null"));
    }

    public static Map<EventType, RoomSelectionPolicy> defaultPolicies() {
        return Map.<EventType, RoomSelectionPolicy>of(
            EventType.LECTURE, new LectureRoomPolicy(),
            EventType.EXAM, new ExamRoomPolicy(),
            EventType.LAB, new LabRoomPolicy(),
            EventType.HYBRID, new HybridRoomPolicy()
        );
    }

    public Booking book(BookingRequest request) {
        Objects.requireNonNull(request, "request must not be null");

        RoomSelectionPolicy policy = policies.get(request.type());
        if (policy == null) {
            throw new UnsupportedOperationException("Event type not supported: " + request.type());
        }

        Optional<Room> selected = policy.select(
            request,
            rooms,
            room -> isFree(room, request)
        );
        Room chosen = selected.orElseThrow(() -> new IllegalStateException("No suitable room available"));

        Booking booking = new Booking(nextId++, chosen, request);
        bookings.add(booking);

        for (BookingEventListener listener : listeners) {
            listener.onBookingCreated(booking);
        }
        return booking;
    }

    public boolean cancel(long bookingId) {
        for (int i = 0; i < bookings.size(); i++) {
            Booking current = bookings.get(i);
            if (current.id() == bookingId) {
                bookings.remove(i);
                for (BookingEventListener listener : listeners) {
                    listener.onBookingCancelled(current);
                }
                return true;
            }
        }
        return false;
    }

    public List<Booking> allBookings() {
        return List.copyOf(bookings);
    }

    private boolean isFree(Room room, BookingRequest request) {
        LocalDate date = request.date();
        TimeInterval requested = new TimeInterval(request.start(), request.end());

        for (TimeInterval busy : timetableSource.busyIntervals(room.id(), date)) {
            if (busy.overlaps(requested)) {
                return false;
            }
        }

        for (Booking current : bookings) {
            BookingRequest existing = current.request();
            if (current.room().id().equals(room.id())
                    && existing.date().equals(date)
                    && new TimeInterval(existing.start(), existing.end()).overlaps(requested)) {
                return false;
            }
        }
        return true;
    }
}