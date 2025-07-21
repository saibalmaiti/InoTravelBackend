package com.example.travelbookingbackend.common.enums;

public enum BookingStatus {
    PENDING,
    CONFIRMED,
    CANCELLED,
    EXPIRED, //for bookings timeout by scheduler
    COMPLETED
}
