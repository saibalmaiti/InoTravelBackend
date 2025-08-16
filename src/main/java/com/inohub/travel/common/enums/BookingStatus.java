package com.inohub.travel.common.enums;

public enum BookingStatus {
    PENDING,
    AWAITING_ADMIN_CONFIRMATION,
    AWAITING_CUSTOMER_PAYMENT,
    CONFIRMED,
    CANCELLED,
    EXPIRED, //for bookings timeout by scheduler
    REJECTED,
    COMPLETED
}
