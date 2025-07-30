package com.inohub.travel.common.enums;

public enum BookingStatus {
    PENDING,
    CONFIRMED,
    CANCELLED,
    EXPIRED, //for bookings timeout by scheduler
    COMPLETED
}
