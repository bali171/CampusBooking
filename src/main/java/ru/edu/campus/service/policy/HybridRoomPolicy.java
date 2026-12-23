package ru.edu.campus.service.policy;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

import ru.edu.campus.model.BookingRequest;
import ru.edu.campus.model.Room;
import ru.edu.campus.model.RoomType;

public final class HybridRoomPolicy implements RoomSelectionPolicy {

    @Override
    public Optional<Room> select(
            BookingRequest request,
            List<Room> rooms,
            Predicate<Room> isFree) {

        return rooms.stream()
                .filter(room -> room.type() != RoomType.COMPUTER_LAB)
                .filter(Room::projector)
                .filter(Room::videoSystem)
                .filter(room -> room.capacity() >= request.attendees())
                .filter(isFree)
                .min(Comparator.comparingInt(Room::capacity));
    }
}