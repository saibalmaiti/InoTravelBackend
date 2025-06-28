package com.example.travelbookingbackend.hotelservice.repo;

import com.example.travelbookingbackend.hotelservice.entity.HotelMedia;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HotelMediaRepo extends JpaRepository<HotelMedia, Long> {
}
