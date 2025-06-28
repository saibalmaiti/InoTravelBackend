package com.example.travelbookingbackend.hotelservice.repo;

import com.example.travelbookingbackend.hotelservice.entity.NearbyAttraction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NearbyAttractionRepo extends JpaRepository<NearbyAttraction, Long> {
}
