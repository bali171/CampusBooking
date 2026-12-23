package ru.edu.campus.service;

import ru.edu.campus.model.Booking;

public interface BookingEventListener {
    void onBookingCreated(Booking booking);

    void onBookingCancelled(Booking booking);
}