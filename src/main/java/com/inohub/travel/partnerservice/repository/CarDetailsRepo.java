package com.inohub.travel.partnerservice.repository;

import com.inohub.travel.carservice.enums.CarType;
import com.inohub.travel.partnerservice.entity.CarDetails;
import com.inohub.travel.partnerservice.entity.Partner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface CarDetailsRepo extends JpaRepository<CarDetails, Long> {
    List<CarDetails> findAllByPartner(Partner partner);

    @Query("""
            SELECT cd FROM CarDetails cd
            WHERE NOT EXISTS (
            SELECT 1 FROM PartnerCarPackageBooking b
                    WHERE b.car = cd
                      AND b.status IN ('PAYMENT_AUTHORIZED', 'CONFIRMED')
                      AND b.startDate <= :reqEnd
                      AND b.endDate >= :reqStart
            )
            AND cd.carType = :carType
            AND cd.carModel = :carModel
            AND cd.isActive = true
            """)
    Page<CarDetails> findAllAvailableCar(LocalDate reqStart, LocalDate reqEnd, CarType carType, String carModel, Pageable pageable);
}
