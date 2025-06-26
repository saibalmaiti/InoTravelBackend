package com.example.travelbookingbackend.partnerService.repository;

import com.example.travelbookingbackend.partnerService.entity.Partner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PartnerRepository extends JpaRepository<Partner, String> {
}