package com.inohub.travel.hotelservice.repo;

import com.inohub.travel.common.entity.Location;
import com.inohub.travel.hotelservice.entity.Hotel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface HotelRepo extends JpaRepository<Hotel, Long>{
    List<Hotel> findByPartnerId(String partnerId);

//    SELECT DISTINCT h FROM Hotel h
//    JOIN h.rooms r
//    JOIN h.tags t
//    JOIN h.amenities am
//    WHERE h.location IN :locations
//    AND (:minPrice IS NULL OR r.pricePerNight >= :minPrice)
//    AND (:maxPrice IS NULL OR r.pricePerNight <= :maxPrice)
//    AND (:tags IS NULL OR t.name IN :tags)
//    AND (:amenities IS NULL OR am.name IN :amenities)
//    AND (:reqRoomCount <= (
//            r.totalRooms - COALESCE((
//            SELECT SUM(rl.bookedCount)
//    FROM RoomBookingLedgerV2 rl
//    WHERE rl.room.id = r.id
//    AND rl.bookingDate BETWEEN :checkIn AND :checkOut
//    AND rl.status IN ('PENDING', 'CONFIRMED', 'PAYMENT_AUTHORIZED')
//                    ), 0)
//                            ))

    //need to test if combined room count of all type is more than the req, then hotel is coming or not
    @Query("""
                          SELECT DISTINCT h FROM Hotel h
                          WHERE h.location IN :locations
                            AND (:tags IS NULL OR EXISTS (
                                SELECT 1 FROM h.tags t WHERE t.name IN :tags
                            ))
                            AND (:amenities IS NULL OR EXISTS (
                                SELECT 1 FROM h.amenities am WHERE am.name IN :amenities \s
                            ))
                            AND :reqRoomCount <= (
                                SELECT SUM(
                                    r.totalRooms - COALESCE((
                                        SELECT SUM(rl.bookedCount)
                                        FROM RoomBookingLedgerV2 rl
                                        WHERE rl.room.id = r.id
                                          AND rl.bookingDate BETWEEN :checkIn AND :checkOut
                                          AND rl.status IN ('PENDING', 'CONFIRMED', 'PAYMENT_AUTHORIZED')
                                    ), 0)
                                )
                                FROM Room r
                                WHERE r.hotel.id = h.id
                                  AND (:minPrice IS NULL OR r.pricePerNight >= :minPrice)
                                  AND (:maxPrice IS NULL OR r.pricePerNight <= :maxPrice)
                            )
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
