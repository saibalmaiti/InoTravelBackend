package com.example.travelbookingbackend.hotelservice.repo;

import com.example.travelbookingbackend.hotelservice.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RoomRepo extends JpaRepository<Room, Long> {
    boolean existsByHotelIdAndNameIgnoreCase(Long hotelId, String name);

    List<Room> findByHotelId(Long hotelId);
}
