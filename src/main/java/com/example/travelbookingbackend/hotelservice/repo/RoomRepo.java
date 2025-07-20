package com.example.travelbookingbackend.hotelservice.repo;

import com.example.travelbookingbackend.hotelservice.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRepo extends JpaRepository<Room, Long> {
    boolean existsByHotelIdAndNameIgnoreCase(Long hotelId, String name);

    List<Room> findByHotelId(Long hotelId);
    Optional<Room> findByIdAndHotel_Id(Long roomId, Long hotelId);
}
