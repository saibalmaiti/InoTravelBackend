package com.inohub.travel.common.constants;

import java.time.Duration;

public class AppConstants {
    private AppConstants() {}
    public static final double COMMISSION_PERCENTAGE = 0.10;
    public static final double DEFAULT_INITIAL_HOTEL_PAYMENT = 499.00;
    public static final double DEFAULT_INITIAL_CAR_PACKAGE_PAYMENT = 499.00;
    public static final Duration INTIAL_BOOKING_EXPIRY_DURATION = Duration.ofMinutes(30);
    public static final Duration FINAL_BOOKING_EXPIRY_DURATION = Duration.ofHours(48);
    public static final int FULL_HOTEL_REFUND_LIMIT = 9;
    public static final int FULL_CAR_PACKAGE_REFUND_LIMIT = 9;
}
