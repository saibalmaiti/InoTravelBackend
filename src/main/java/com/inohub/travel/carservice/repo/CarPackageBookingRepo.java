package com.inohub.travel.carservice.repo;

import com.inohub.travel.carservice.entity.CarPackageBooking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CarPackageBookingRepo extends JpaRepository<CarPackageBooking, Long> {
}
