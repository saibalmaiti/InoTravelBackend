package com.example.travelbookingbackend.partnerservice.repository;

import com.example.travelbookingbackend.common.enums.PartnerStatus;
import com.example.travelbookingbackend.partnerservice.entity.Partner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PartnerRepository extends JpaRepository<Partner, String> {
    List<Partner> findAllByStatus(PartnerStatus status);
}