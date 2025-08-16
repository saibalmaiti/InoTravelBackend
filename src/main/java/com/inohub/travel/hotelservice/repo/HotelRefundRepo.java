package com.inohub.travel.hotelservice.repo;

import com.inohub.travel.common.enums.RefundStatus;
import com.inohub.travel.hotelservice.entity.HotelRefund;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface HotelRefundRepo extends JpaRepository<HotelRefund, Long> {
    Optional<HotelRefund> findByBookingGroupCode(String bookingGroupCode);

    Optional<HotelRefund> findByRazorpayRefundId(String razorpayRefundId);

    @Query("""
            SELECT SUM(hr.refundAmount)
            FROM HotelRefund hr
            JOIN BookingGroup bg ON hr.bookingGroupCode = bg.bookingGroupCode
            JOIN RoomBookingV2 rb ON rb.bookingGroup = bg
            WHERE bg.hotel.id = :hotelId
              AND hr.status = :status
              AND rb.checkOut > :from
              AND rb.checkIn <= :to
            """)
    Double sumRefundByStatusHotelIdInRange(@Param("hotelId") long hotelId, @Param("status")RefundStatus status, @Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query(value = """
    SELECT
        EXTRACT(MONTH FROM hr.created_at) AS month,
        COALESCE(SUM(hr.refund_amount), 0) AS refund_total
    FROM hotel_refund hr
    JOIN booking_group bg ON hr.booking_group_code = bg.booking_group_code
    WHERE bg.hotel_id = :hotelId
      AND hr.status = 'COMPLETED'
      AND EXTRACT(YEAR FROM hr.created_at) = :year
    GROUP BY month
    ORDER BY month
""", nativeQuery = true)
    List<Object[]> getMonthlyRefunds(@Param("hotelId") Long hotelId, @Param("year") int year);

    List<HotelRefund> findAllByBookingGroupCode(String bookingGroupCode);
}

