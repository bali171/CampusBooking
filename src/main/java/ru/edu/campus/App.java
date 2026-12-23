
package ru.edu.campus;

import ru.edu.campus.data.DemoData;
import ru.edu.campus.external.LegacyTimetableApi;
import ru.edu.campus.external.ModernTimetableApi;
import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.EventType;
import ru.edu.campus.service.BookingService;
import ru.edu.campus.service.ReceiptFormatter;
import ru.edu.campus.service.timetable.LegacyTimetableAdapter;
import ru.edu.campus.service.timetable.ModernTimetableAdapter;
import ru.edu.campus.service.timetable.TimetableSource;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public final class App {

    public static void main(String[] args) {
        System.out.println("ARGS: " + java.util.Arrays.toString(args));
        // Выбираем источник расписания
        TimetableSource timetableSource;

        String mode = args.length > 0 ? args[0].trim() : "legacy";

        System.out.println("MODE: [" + mode + "]");
        System.out.println("EQUALS: " + mode.equalsIgnoreCase("modern"));

        if (mode.equalsIgnoreCase("modern")) {
        timetableSource = new ModernTimetableAdapter(
                new ModernTimetableApi()
        );
        System.out.println("MODERN API SELECTED");
    }   else {
        timetableSource = new LegacyTimetableAdapter(
                new LegacyTimetableApi()
        );
        System.out.println("LEGACY API SELECTED");
    }
        // Создаём сервис бронирования
        BookingService bookingService = new BookingService(
                DemoData.rooms(),
                timetableSource,
                BookingService.defaultPolicies(),
                List.of()
        );

        ReceiptFormatter formatter = new ReceiptFormatter();
        LocalDate day = LocalDate.of(2026, 12, 1);

        var lecture = bookingService.book(new BookingRequest(
                EventType.LECTURE, 25, day,
                LocalTime.of(11, 0), LocalTime.of(12, 0),
                "Dr. Ivanova"
        ));

        var exam = bookingService.book(new BookingRequest(
                EventType.EXAM, 21, day,
                LocalTime.of(11, 0), LocalTime.of(12, 0),
                "Prof. Petrov"
        ));

        var lab = bookingService.book(new BookingRequest(
                EventType.LAB, 16, day,
                LocalTime.of(12, 0), LocalTime.of(13, 0),
                "Assistant Kim"
        ));

        var hybrid = bookingService.book(new BookingRequest(
                EventType.HYBRID, 25, day,
                LocalTime.of(11, 0), LocalTime.of(12, 0),
                "Dr. Hybrid"
        ));

        System.out.println(formatter.format(lecture));
        System.out.println(formatter.format(exam));
        System.out.println(formatter.format(lab));
        System.out.println(formatter.format(hybrid));
    }
}
