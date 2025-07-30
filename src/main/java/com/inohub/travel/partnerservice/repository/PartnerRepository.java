package com.inohub.travel.partnerservice.repository;

import com.inohub.travel.common.enums.PartnerStatus;
import com.inohub.travel.partnerservice.entity.Partner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PartnerRepository extends JpaRepository<Partner, String> {
    List<Partner> findAllByStatus(PartnerStatus status);
}