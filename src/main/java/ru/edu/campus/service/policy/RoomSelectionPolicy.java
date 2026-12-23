package ru.edu.campus.service.policy;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.Room;

public interface RoomSelectionPolicy {

    Optional<Room> select(
            BookingRequest request,
            List<Room> rooms,
            Predicate<Room> isFree
    );
}