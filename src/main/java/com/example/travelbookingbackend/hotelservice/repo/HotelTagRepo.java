package com.example.travelbookingbackend.hotelservice.repo;

import com.example.travelbookingbackend.hotelservice.entity.HotelTag;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HotelTagRepo extends JpaRepository<HotelTag, Long> {
}
