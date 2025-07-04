package com.example.travelbookingbackend.hotelservice.repo;

import com.example.travelbookingbackend.hotelservice.entity.RoomBookingV2;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomBookingV2Repo extends JpaRepository<RoomBookingV2, Long> {
}
