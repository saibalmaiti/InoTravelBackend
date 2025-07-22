package com.example.travelbookingbackend.hotelservice.repo;

import com.example.travelbookingbackend.hotelservice.entity.RoomBookingV2;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface RoomBookingV2Repo extends JpaRepository<RoomBookingV2, Long> {
    //analytics queries
    @Query(value = """
                SELECT SUM(rb.number_of_rooms * (rb.check_out - rb.check_in))
                FROM room_bookings_v2 rb
                JOIN booking_group bg ON rb.group_id = bg.id
                WHERE bg.hotel_id = :hotelId
                  AND bg.status = 'CONFIRMED'
                  AND rb.check_out > :from
                  AND rb.check_in <= :to
            """, nativeQuery = true)
    Long getTotalBookedRoomNightsPostgres(
            @Param("hotelId") Long hotelId,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to
    );

    @Query("""
    SELECT rb
    FROM RoomBookingV2 rb
    JOIN rb.bookingGroup bg
    WHERE bg.hotel.id = :hotelId
      AND bg.status = 'CONFIRMED'
      AND rb.checkIn = :checkInDate
""")
    List<RoomBookingV2> findTodayCheckInsByHotel(@Param("hotelId") Long hotelId,
                                                 @Param("checkInDate") LocalDate checkInDate);

}
