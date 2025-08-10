package com.inohub.travel.common.enums;

public enum BookingStatus {
    PENDING,
    AWAITING_ADMIN_CAPTURE,
    CONFIRMED,
    CANCELLED,
    EXPIRED, //for bookings timeout by scheduler
    REJECTED,
    COMPLETED
}
