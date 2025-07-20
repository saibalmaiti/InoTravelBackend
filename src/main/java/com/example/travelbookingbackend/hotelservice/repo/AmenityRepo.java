package com.example.travelbookingbackend.hotelservice.repo;

import com.example.travelbookingbackend.hotelservice.entity.Amenity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AmenityRepo extends JpaRepository<Amenity, Long> {
}
