package com.inohub.travel.carpickupservice.repo;

import com.inohub.travel.carpickupservice.entity.PickUpBooking;
import com.inohub.travel.common.enums.BookingStatus;
import com.inohub.travel.profileservice.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PickUpBookingRepo extends JpaRepository<PickUpBooking, Long> {
    List<PickUpBooking> findAllByUser(User user);

    Optional<PickUpBooking> findByCarDetails_IdAndJourneyStartDateAfter(Long carDetailsId, LocalDateTime journeyStartDateAfter);

    Optional<PickUpBooking> findFirstByCarDetails_IdAndJourneyStartDateGreaterThanEqualAndStatusOrderByJourneyStartDateAsc(Long carDetailsId, LocalDateTime journeyStartDateGreaterThanEqual, BookingStatus status);

    List<PickUpBooking> findByCarDetails_Id(Long carId);

    List<PickUpBooking> findByJourneyStartDateAfterAndStatus(LocalDateTime journeyStartDateAfter, BookingStatus status);

    Long countByJourneyStartDateAfterAndStatus(LocalDateTime journeyStartDateAfter, BookingStatus status);

    Optional<PickUpBooking> findFirstByUserAndJourneyStartDateGreaterThanEqualOrderByJourneyStartDateAsc(User user, LocalDateTime now);

    List<PickUpBooking> findAllByUserOrderByJourneyStartDateAsc(User user);

    Optional<PickUpBooking> findFirstByUserAndJourneyStartDateGreaterThanEqualAndStatusOrderByJourneyStartDateAsc(User user, LocalDateTime now, BookingStatus status);

    Optional<PickUpBooking> findByBookingGroupCode(String bookingGroupCode);
}
