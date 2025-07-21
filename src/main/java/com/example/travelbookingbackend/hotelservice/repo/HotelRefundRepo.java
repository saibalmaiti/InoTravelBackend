package com.example.travelbookingbackend.hotelservice.repo;

import com.example.travelbookingbackend.hotelservice.entity.HotelRefund;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HotelRefundRepo extends JpaRepository<HotelRefund, Long> {
    Optional<HotelRefund> findByBookingGroupCode(String bookingGroupCode);

    Optional<HotelRefund> findByRazorpayRefundId(String razorpayRefundId);
}
