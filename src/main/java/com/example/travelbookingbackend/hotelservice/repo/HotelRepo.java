package com.example.travelbookingbackend.hotelservice.repo;

import com.example.travelbookingbackend.common.entity.Location;
import com.example.travelbookingbackend.hotelservice.entity.Hotel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.security.core.parameters.P;

import java.time.LocalDate;
import java.util.List;

public interface HotelRepo extends JpaRepository<Hotel, Long>, JpaSpecificationExecutor<Hotel> {
    List<Hotel> findByPartnerId(String partnerId);

    @Query("""
            SELECT DISTINCT h FROM Hotel h
            JOIN h.rooms r
            JOIN h.tags t
            JOIN h.amenities am
            WHERE h.location IN :locations
              AND (:minPrice IS NULL OR r.pricePerNight >= :minPrice)
              AND (:maxPrice IS NULL OR r.pricePerNight <= :maxPrice)
              AND (:tags IS NULL OR t.name IN :tags)
              AND (:amenities IS NULL OR am.name IN :amenities)
              AND (:reqRoomCount <= (
                    r.totalRooms - COALESCE((
                        SELECT SUM(rl.bookedCount)
                        FROM RoomBookingLedger rl
                        WHERE rl.room.id = r.id
                          AND rl.bookingDate BETWEEN :checkIn AND :checkOut
                          AND rl.status IN ('PENDING', 'CONFIRMED')
                    ), 0)
              ))
            """)
    Page<Hotel> findHotelsWithAvailability(
            @Param("locations") List<Location> locations,
            @Param("checkIn") LocalDate checkIn,
            @Param("checkOut") LocalDate checkOut,
            @Param("reqRoomCount") int reqRoomCount,
            @Param("minPrice") Double minPrice,
            @Param("maxPrice") Double maxPrice,
            @Param("tags") List<String> tags,
            @Param("amenities") List<String> amenities,
            Pageable pageable
    );

}
