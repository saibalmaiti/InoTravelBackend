package com.inohub.travel.hotelservice.repo;

import com.inohub.travel.hotelservice.entity.Amenity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AmenityRepo extends JpaRepository<Amenity, Long> {
}
