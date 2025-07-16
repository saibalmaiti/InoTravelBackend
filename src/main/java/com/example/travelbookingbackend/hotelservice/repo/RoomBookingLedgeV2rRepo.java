package com.example.travelbookingbackend.hotelservice.repo;

import com.example.travelbookingbackend.common.enums.LedgerStatus;
import com.example.travelbookingbackend.hotelservice.entity.RoomBookingLedger;
import com.example.travelbookingbackend.hotelservice.entity.RoomBookingLedgerV2;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface RoomBookingLedgeV2rRepo extends JpaRepository<RoomBookingLedgerV2, Long> {

    @Query("SELECT rl FROM RoomBookingLedgerV2 rl WHERE rl.room.id = :roomId AND rl.bookingDate BETWEEN :checkIn AND :checkOut")
    List<RoomBookingLedger> findLedgersForRoomAndDateRange(
            @Param("roomId") Long roomId,
            @Param("checkIn") LocalDate checkIn,
            @Param("checkOut") LocalDate checkOut
    );

    @Query("SELECT COALESCE(SUM(rl.bookedCount), 0) FROM RoomBookingLedgerV2 rl " +
            "WHERE rl.room.id = :roomId AND rl.bookingDate = :date AND rl.status IN :statuses")
    int getTotalBookedCountByRoomIdAndDateAndStatusIn(Long roomId, LocalDate date, List<LedgerStatus> statuses);

    @Query("""
                SELECT rl.room.id, rl.bookingDate, SUM(rl.bookedCount)
                FROM RoomBookingLedgerV2 rl
                WHERE rl.room.id IN :roomIds
                  AND rl.bookingDate IN :bookingDates
                  AND rl.status IN :statuses
                GROUP BY rl.room.id, rl.bookingDate
            """)
    List<Object[]> getBookedCountsGroupedByRoomAndDate(
            @Param("roomIds") List<Long> roomIds,
            @Param("bookingDates") List<LocalDate> bookingDates,
            @Param("statuses") List<LedgerStatus> statuses);

    @Modifying
    @Transactional
    @Query(value = """
            INSERT INTO room_booking_ledger_v2 (
                room_id, booking_id, booking_date, booked_count, status, created_at, updated_at
            )
            VALUES (
                :roomId, :bookingId, :bookingDate, :bookedCount, :status, now(), now()
            )
            ON CONFLICT (room_id, booking_date, status)
            DO UPDATE SET 
                booked_count = room_booking_ledger_v2.booked_count + EXCLUDED.booked_count,
                updated_at = now()
            """, nativeQuery = true)
    void upsertLedger(
            @Param("roomId") Long roomId,
            @Param("bookingId") Long bookingId,
            @Param("bookingDate") LocalDate bookingDate,
            @Param("bookedCount") int bookedCount,
            @Param("status") String status
    );

    @Query("""
            SELECT rbl.room.id AS roomId,
                   rbl.bookingDate AS bookingDate,
                   SUM(rbl.bookedCount) AS bookedCount
            FROM RoomBookingLedgerV2 rbl
            WHERE rbl.room.id IN :roomIds
              AND rbl.bookingDate BETWEEN :startDate AND :endDate
              AND rbl.status IN :statuses
            GROUP BY rbl.room.id, rbl.bookingDate
            """)
    List<Object[]> findBookedCountsForRoomsInRange(
            @Param("roomIds") List<Long> roomIds,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("statuses") List<LedgerStatus> statuses
    );

    @Modifying
    @Transactional
    @Query("""
                DELETE FROM RoomBookingLedgerV2 rbl
                WHERE rbl.bookedCount = 0
            """)
    void deleteAllZeroBookedCountEntries();


}
