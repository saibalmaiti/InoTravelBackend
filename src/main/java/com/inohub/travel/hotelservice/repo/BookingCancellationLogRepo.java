package com.inohub.travel.hotelservice.repo;

import com.inohub.travel.hotelservice.entity.BookingCancellationLog;
import com.inohub.travel.hotelservice.entity.BookingGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BookingCancellationLogRepo extends JpaRepository<BookingCancellationLog, Long> {
    Optional<BookingCancellationLog> findByBookingGroup(BookingGroup bookingGroup);
}
