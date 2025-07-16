package com.example.travelbookingbackend.hotelservice.repo;

import com.example.travelbookingbackend.hotelservice.entity.BookingGroup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BookingGroupRepo extends JpaRepository<BookingGroup, Long> {
    Optional<BookingGroup> findByRazorpayOrderId(String razorpayOrderId);
}
