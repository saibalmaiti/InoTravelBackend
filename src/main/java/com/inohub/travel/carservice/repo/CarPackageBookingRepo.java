package com.inohub.travel.carservice.repo;

import com.inohub.travel.carservice.entity.CarPackageBooking;
import com.inohub.travel.common.enums.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CarPackageBookingRepo extends JpaRepository<CarPackageBooking, Long> {
    long countPackageBookingByStatus(BookingStatus status);

    List<CarPackageBooking> findAllByStatus(BookingStatus status);
}
