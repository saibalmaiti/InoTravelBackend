package com.example.travelbookingbackend.hotelservice.repo;

import com.example.travelbookingbackend.hotelservice.entity.RoomBooking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
@Repository
public interface RoomBookingRepo extends JpaRepository<RoomBooking, Long> {

    List<RoomBooking> findByRoom_IdAndCheckInLessThanEqualAndCheckOutGreaterThanEqual(
            Long roomId, LocalDate end, LocalDate start);

    Optional<RoomBooking> findByRazorpayOrderId(String orderId);
}
