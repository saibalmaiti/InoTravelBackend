package com.inohub.travel.carservice.repo;

import com.inohub.travel.carservice.entity.CarPackageBooking;
import com.inohub.travel.common.enums.BookingStatus;
import com.inohub.travel.profileservice.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface CarPackageBookingRepo extends JpaRepository<CarPackageBooking, Long> {
    long countPackageBookingByStatus(BookingStatus status);

    List<CarPackageBooking> findAllByStatus(BookingStatus status);

    Page<CarPackageBooking> findByUserAndStatusIn(User user, List<BookingStatus> status, Pageable pageable);

    Page<CarPackageBooking> findByUser(User user, Pageable pageable);

    Optional<CarPackageBooking> findByBookingGroupCode(String bookingGroupCode);

    @Query("SELECT cpb FROM CarPackageBooking cpb WHERE cpb.journeyStartDate = :journeyStartDate AND cpb.status='CONFIRMED'")
    List<CarPackageBooking> findConfirmedByJourneyStartDate(@Param("journeyStartDate") LocalDate journeyStartDate);

    @Query("""
        SELECT cpb FROM CarPackageBooking cpb
        WHERE cpb.status IN ('PENDING', 'AWAITING_CUSTOMER_PAYMENT')
        AND cpb.expiryAt <= :now
        """)
    List<CarPackageBooking> findExpiredBookings(@Param("now") LocalDateTime now);
}
