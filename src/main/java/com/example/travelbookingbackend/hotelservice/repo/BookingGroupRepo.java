package com.example.travelbookingbackend.hotelservice.repo;

import com.example.travelbookingbackend.common.enums.BookingStatus;
import com.example.travelbookingbackend.hotelservice.entity.BookingGroup;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BookingGroupRepo extends JpaRepository<BookingGroup, Long> {
    Optional<BookingGroup> findByRazorpayOrderId(String razorpayOrderId);

    @Query("""
    SELECT bg FROM BookingGroup bg
    WHERE bg.status = 'PENDING'
    AND bg.createdAt < :cutoffTime
""")
    List<BookingGroup> findStalePendingBookings(@Param("cutoffTime") LocalDateTime cutoffTime);

    Page<BookingGroup> findByUserId(String uid, Pageable pageable);

    Page<BookingGroup> findByUserIdAndStatus(String uid, BookingStatus status, Pageable pageable);

    Optional<BookingGroup> findByBookingGroupCode(String bookingGroupCode);
}
