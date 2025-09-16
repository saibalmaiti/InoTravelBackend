package com.inohub.travel.partnerservice.repository;

import com.inohub.travel.partnerservice.entity.PartnerCarPackageBooking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PartnerCarPackageBookingRepo extends JpaRepository<PartnerCarPackageBooking, Long> {
}
