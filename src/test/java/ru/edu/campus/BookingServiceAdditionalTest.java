package ru.edu.campus;

import org.junit.jupiter.api.Test;

import ru.edu.campus.data.DemoData;
import ru.edu.campus.external.LegacyTimetableApi;
import ru.edu.campus.external.ModernTimetableApi;
import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.EventType;
import ru.edu.campus.service.BookingService;
import ru.edu.campus.service.timetable.LegacyTimetableAdapter;
import ru.edu.campus.service.timetable.ModernTimetableAdapter;
import ru.edu.campus.service.timetable.TimetableSource;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BookingServiceAdditionalTest {

    private final LocalDate day = LocalDate.of(2026, 12, 1);

    private BookingRequest request(String start, String end) {
        return new BookingRequest(
                EventType.HYBRID,
                25,
                day,
                LocalTime.parse(start),
                LocalTime.parse(end),
                "Test Organizer"
        );
    }

    private BookingService service(TimetableSource source) {
        return new BookingService(
                DemoData.rooms(),
                source,
                BookingService.defaultPolicies(),
                List.of()
        );
    }

    @Test
    void hybridSelectsSmallestSuitableRoom() {
        BookingService service = service(
                new LegacyTimetableAdapter(new LegacyTimetableApi())
        );

        assertEquals(
                "A101",
                service.book(request("11:00", "12:00")).room().id()
        );
    }

    @Test
    void hybridSelectsAnotherRoomWhenSmallestIsBusy() {
        BookingService service = service(
                new LegacyTimetableAdapter(new LegacyTimetableApi())
        );

        assertEquals(
                "E201",
                service.book(request("09:30", "10:00")).room().id()
        );
    }

    @Test
    void legacyApiSelectsExpectedRoom() {
        BookingService service = service(
                new LegacyTimetableAdapter(new LegacyTimetableApi())
        );

        assertEquals(
                "A101",
                service.book(request("11:00", "12:00")).room().id()
        );
    }

    @Test
    void modernApiSelectsSameRoomAsLegacyApi() {
        BookingService service = service(
                new ModernTimetableAdapter(new ModernTimetableApi())
        );

        assertEquals(
                "A101",
                service.book(request("11:00", "12:00")).room().id()
        );
    }
}