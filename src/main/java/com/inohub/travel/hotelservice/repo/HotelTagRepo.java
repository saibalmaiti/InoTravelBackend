package com.inohub.travel.hotelservice.repo;

import com.inohub.travel.hotelservice.entity.HotelTag;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HotelTagRepo extends JpaRepository<HotelTag, Long> {
}
