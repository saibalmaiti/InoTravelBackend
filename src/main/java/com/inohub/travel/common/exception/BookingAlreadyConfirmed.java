package com.inohub.travel.common.exception;

public class BookingAlreadyConfirmed extends RuntimeException {
    public BookingAlreadyConfirmed(String message) {
        super(message);
    }
}
