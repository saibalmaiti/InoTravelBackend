package com.inohub.travel.hotelservice.repo;

import com.inohub.travel.hotelservice.entity.NearbyAttraction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NearbyAttractionRepo extends JpaRepository<NearbyAttraction, Long> {
}
