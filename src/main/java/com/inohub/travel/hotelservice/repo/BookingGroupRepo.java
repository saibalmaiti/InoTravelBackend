package com.inohub.travel.hotelservice.repo;

import com.inohub.travel.common.enums.BookingStatus;
import com.inohub.travel.hotelservice.entity.BookingGroup;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BookingGroupRepo extends JpaRepository<BookingGroup, Long> {

    @Query("""
                SELECT bg FROM BookingGroup bg
                WHERE bg.status IN ('PENDING', 'AWAITING_CUSTOMER_PAYMENT')
                AND bg.expiryAt <= :cutoffTime
            """)
    List<BookingGroup> findStalePendingBookings(@Param("cutoffTime") LocalDateTime cutoffTime);

    Page<BookingGroup> findByUserId(String uid, Pageable pageable);

    Page<BookingGroup> findByUserIdAndStatusIn(String uid, List<BookingStatus> statuses, Pageable pageable);

    Optional<BookingGroup> findByBookingGroupCode(String bookingGroupCode);

    //Analytics queries
    @Query("""
                SELECT bg.status, COUNT(bg)
                FROM BookingGroup bg
                JOIN RoomBookingV2 rb ON rb.bookingGroup = bg
                WHERE bg.hotel.id = :hotelId
                  AND bg.status IN :statuses
                  AND rb.checkOut > :from
                  AND rb.checkIn <= :to
                GROUP BY bg.status
            """)
    List<Object[]> countBookingsGroupedByStatus(
            @Param("hotelId") Long hotelId,
            @Param("statuses") List<BookingStatus> statuses,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to
    );

    @Query("""
                    SELECT bg.status, SUM(bg.totalPrice)
                    FROM BookingGroup bg
                    JOIN RoomBookingV2 rb ON rb.bookingGroup = bg
                    WHERE bg.hotel.id = :hotelId
                     AND bg.status IN :statuses
                     AND rb.checkOut > :from
                     AND rb.checkIn <= :to
                    GROUP BY bg.status
            """)
    List<Object[]> getEarningGroupByStatus(
            @Param("hotelId") Long hotelId,
            @Param("statuses") List<BookingStatus> status,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to
    );

    @Query(value = """
                SELECT
                    EXTRACT(MONTH FROM bg.created_at) AS month,
                    COALESCE(SUM(bg.total_price), 0) AS total_income
                FROM booking_group bg
                WHERE bg.hotel_id = :hotelId
                  AND bg.status IN ('CONFIRMED', 'COMPLETED', 'CANCELLED')
                  AND bg.razorpay_payment_id IS NOT NULL
                  AND EXTRACT(YEAR FROM bg.created_at) = :year
                GROUP BY month
                ORDER BY month
            """, nativeQuery = true)
    List<Object[]> getMonthlyBookingIncome(@Param("hotelId") Long hotelId, @Param("year") int year);

    @Query("""
                SELECT bg
                FROM BookingGroup bg
                LEFT JOIN FETCH bg.roomBookings rb
                WHERE bg.hotel.id = :hotelId
                  AND bg.createdAt >= :from
                ORDER BY bg.createdAt DESC
            """)
    List<BookingGroup> findRecentBookingsByHotelSince(
            @Param("hotelId") Long hotelId,
            @Param("from") LocalDateTime from
    );

    @Query("SELECT DISTINCT bg FROM BookingGroup bg JOIN bg.roomBookings rb WHERE rb.checkIn = :checkInDate AND bg.status='CONFIRMED'")
    List<BookingGroup> findConfirmedByCheckInDate(@Param("checkInDate") LocalDate checkInDate);

    Long countBookingGroupByStatus(BookingStatus status);

    List<BookingGroup> findBookingGroupByStatus(BookingStatus status);

}
