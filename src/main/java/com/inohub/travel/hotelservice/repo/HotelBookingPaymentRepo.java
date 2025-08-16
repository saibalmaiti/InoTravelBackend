package com.inohub.travel.hotelservice.repo;

import com.inohub.travel.hotelservice.entity.HotelBookingPayment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface HotelBookingPaymentRepo extends JpaRepository<HotelBookingPayment, Long> {
    Optional<HotelBookingPayment> findByRazorpayOrderId(String razorpayOrderId);
}
