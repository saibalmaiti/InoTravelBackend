package com.example.travelbookingbackend.hotelservice.repo;

import com.example.travelbookingbackend.hotelservice.entity.HotelRefund;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HotelRefundRepo extends JpaRepository<HotelRefund, Long> {
    HotelRefund findByBookingGroupCode(String bookingGroupCode);
}
