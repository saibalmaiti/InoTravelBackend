package com.example.travelbookingbackend.hotelservice.repo;

import com.example.travelbookingbackend.hotelservice.entity.BookingCancellationLog;
import com.example.travelbookingbackend.hotelservice.entity.BookingGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookingCancellationLogRepo extends JpaRepository<BookingCancellationLog, Long> {
    Optional<BookingCancellationLog> findByBookingGroup(BookingGroup bookingGroup);
}
