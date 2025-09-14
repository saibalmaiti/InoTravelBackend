package com.inohub.travel.partnerservice.repository;

import com.inohub.travel.partnerservice.entity.CarDetails;
import com.inohub.travel.partnerservice.entity.Partner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CarDetailsRepo extends JpaRepository<CarDetails, Long> {
    List<CarDetails> findAllByPartner(Partner partner);
}
