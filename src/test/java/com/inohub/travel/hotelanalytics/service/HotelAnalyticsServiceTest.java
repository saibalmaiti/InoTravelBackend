package com.inohub.travel.hotelanalytics.service;

import com.inohub.travel.common.enums.BookingStatus;
import com.inohub.travel.common.enums.PartnerStatus;
import com.inohub.travel.common.enums.RefundStatus;
import com.inohub.travel.common.enums.Role;
import com.inohub.travel.common.exception.ResourceNotFoundException;
import com.inohub.travel.common.exception.UnAuthorizedAccessException;
import com.inohub.travel.hotelanalytics.dto.*;
import com.inohub.travel.hotelservice.entity.*;
import com.inohub.travel.hotelservice.repo.BookingGroupRepo;
import com.inohub.travel.hotelservice.repo.HotelRefundRepo;
import com.inohub.travel.hotelservice.repo.HotelRepo;
import com.inohub.travel.hotelservice.repo.RoomBookingV2Repo;
import com.inohub.travel.partnerservice.entity.Partner;
import com.inohub.travel.profileservice.entity.User;
import com.inohub.travel.profileservice.repository.UserRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HotelAnalyticsServiceTest {

    @Mock
    private BookingGroupRepo bookingGroupRepo;

    @Mock
    private HotelRepo hotelRepo;

    @Mock
    private RoomBookingV2Repo roomBookingV2Repo;

    @Mock
    private HotelRefundRepo hotelRefundRepo;

    @Mock
    private UserRepo userRepo;

    @InjectMocks
    private HotelAnalyticsService hotelAnalyticsService;

    private User testUser;
    private Partner testPartner;
    private Hotel testHotel;
    private Room testRoom1;
    private Room testRoom2;

    @BeforeEach
    void setUp() {
        // Setup test user
        testUser = new User();
        testUser.setUid("test-uid");
        testUser.setName("Test User");
        testUser.setEmail("test@example.com");
        testUser.setRole(Role.PARTNER);

        // Setup test partner
        testPartner = new Partner();
        testPartner.setId("test-uid");
        testPartner.setUser(testUser);
        testPartner.setStatus(PartnerStatus.APPROVED);

        // Setup test rooms
        testRoom1 = new Room();
        testRoom1.setId(1L);
        testRoom1.setTotalRooms(5);
        testRoom1.setPricePerNight(BigDecimal.valueOf(100.0));

        testRoom2 = new Room();
        testRoom2.setId(2L);
        testRoom2.setTotalRooms(3);
        testRoom2.setPricePerNight(BigDecimal.valueOf(150.0));

        // Setup test hotel
        testHotel = new Hotel();
        testHotel.setId(1L);
        testHotel.setName("Test Hotel");
        testHotel.setPartner(testPartner);
        testHotel.setRooms(Arrays.asList(testRoom1, testRoom2));
    }

    @Test
    void validateUser_Success() {
        // Arrange
        when(hotelRepo.findById(1L)).thenReturn(Optional.of(testHotel));

        // Act & Assert
        assertDoesNotThrow(() -> {
            hotelAnalyticsService.validateUser(1L, "test-uid");
        });
        
        verify(hotelRepo).findById(1L);
        verifyNoMoreInteractions(bookingGroupRepo, roomBookingV2Repo, hotelRefundRepo, userRepo);
    }

    @Test
    void validateUser_HotelNotFound_ThrowsException() {
        // Arrange
        when(hotelRepo.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            hotelAnalyticsService.validateUser(999L, "test-uid");
        });
        
        verify(hotelRepo).findById(999L);
        verifyNoMoreInteractions(bookingGroupRepo, roomBookingV2Repo, hotelRefundRepo, userRepo);
    }

    @Test
    void validateUser_UnauthorizedAccess_ThrowsException() {
        // Arrange
        when(hotelRepo.findById(1L)).thenReturn(Optional.of(testHotel));

        // Act & Assert
        assertThrows(UnAuthorizedAccessException.class, () -> {
            hotelAnalyticsService.validateUser(1L, "different-uid");
        });
        
        verify(hotelRepo).findById(1L);
        verifyNoMoreInteractions(bookingGroupRepo, roomBookingV2Repo, hotelRefundRepo, userRepo);
    }

    @Test
    void getBookingSummary_Success() {
        // Arrange
        LocalDate from = LocalDate.now().minusDays(30);
        LocalDate to = LocalDate.now();
        
        when(hotelRepo.findById(1L)).thenReturn(Optional.of(testHotel));
        when(bookingGroupRepo.countBookingsGroupedByStatus(
                eq(1L), 
                eq(Arrays.asList(BookingStatus.CONFIRMED, BookingStatus.COMPLETED, BookingStatus.CANCELLED)),
                eq(from), 
                eq(to)))
                .thenReturn(Arrays.asList(
                        new Object[]{BookingStatus.CONFIRMED, 10L},
                        new Object[]{BookingStatus.COMPLETED, 5L},
                        new Object[]{BookingStatus.CANCELLED, 3L}
                ));
        when(roomBookingV2Repo.getTotalBookedRoomNightsPostgres(eq(1L), eq(from), eq(to)))
                .thenReturn(50L);

        // Act
        HotelBookingSummaryDTO result = hotelAnalyticsService.getBookingSummary(1L, from, to);

        // Assert
        assertNotNull(result);
        assertEquals(18L, result.getTotalBookings()); // 10 + 5 + 3
        assertEquals(15L, result.getConfirmedBookings()); // 10 + 5
        assertEquals(3L, result.getCancelledBookings());
        assertTrue(result.getOccupancyRate() > 0);
        
        verify(hotelRepo).findById(1L);
        verify(bookingGroupRepo).countBookingsGroupedByStatus(
                eq(1L), 
                eq(Arrays.asList(BookingStatus.CONFIRMED, BookingStatus.COMPLETED, BookingStatus.CANCELLED)),
                eq(from), 
                eq(to));
        verify(roomBookingV2Repo).getTotalBookedRoomNightsPostgres(eq(1L), eq(from), eq(to));
    }

    @Test
    void getBookingSummary_HotelNotFound_ThrowsException() {
        // Arrange
        LocalDate from = LocalDate.now().minusDays(30);
        LocalDate to = LocalDate.now();
        
        when(hotelRepo.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            hotelAnalyticsService.getBookingSummary(999L, from, to);
        });
        
        verify(hotelRepo).findById(999L);
        verifyNoMoreInteractions(bookingGroupRepo, roomBookingV2Repo, hotelRefundRepo, userRepo);
    }

    @Test
    void getBookingSummary_ZeroBookings() {
        // Arrange
        LocalDate from = LocalDate.now().minusDays(30);
        LocalDate to = LocalDate.now();
        
        when(hotelRepo.findById(1L)).thenReturn(Optional.of(testHotel));
        when(bookingGroupRepo.countBookingsGroupedByStatus(
                eq(1L), 
                eq(Arrays.asList(BookingStatus.CONFIRMED, BookingStatus.COMPLETED, BookingStatus.CANCELLED)),
                eq(from), 
                eq(to)))
                .thenReturn(Arrays.asList());
        when(roomBookingV2Repo.getTotalBookedRoomNightsPostgres(eq(1L), eq(from), eq(to)))
                .thenReturn(0L);

        // Act
        HotelBookingSummaryDTO result = hotelAnalyticsService.getBookingSummary(1L, from, to);

        // Assert
        assertNotNull(result);
        assertEquals(0L, result.getTotalBookings());
        assertEquals(0L, result.getConfirmedBookings());
        assertEquals(0L, result.getCancelledBookings());
        assertEquals(0.0, result.getOccupancyRate());
        
        verify(hotelRepo).findById(1L);
        verify(bookingGroupRepo).countBookingsGroupedByStatus(
                eq(1L), 
                eq(Arrays.asList(BookingStatus.CONFIRMED, BookingStatus.COMPLETED, BookingStatus.CANCELLED)),
                eq(from), 
                eq(to));
        verify(roomBookingV2Repo).getTotalBookedRoomNightsPostgres(eq(1L), eq(from), eq(to));
    }

    @Test
    void getEarningSummary_Success() {
        // Arrange
        LocalDate from = LocalDate.now().minusDays(30);
        LocalDate to = LocalDate.now();
        
        when(bookingGroupRepo.getEarningGroupByStatus(
                eq(1L), 
                eq(Arrays.asList(BookingStatus.CONFIRMED, BookingStatus.COMPLETED, BookingStatus.CANCELLED)),
                eq(from), 
                eq(to)))
                .thenReturn(Arrays.asList(
                        new Object[]{BookingStatus.CONFIRMED, 1000.0},
                        new Object[]{BookingStatus.COMPLETED, 500.0},
                        new Object[]{BookingStatus.CANCELLED, 200.0}
                ));
        when(hotelRefundRepo.sumRefundByStatusHotelIdInRange(eq(1L), eq(RefundStatus.COMPLETED), eq(from), eq(to)))
                .thenReturn(150.0);

        // Act
        HotelEarningSummaryDTO result = hotelAnalyticsService.getEarningSummary(1L, from, to);

        // Assert
        assertNotNull(result);
        assertEquals(1700.0, result.getTotalIncome()); // 1000 + 500 + 200
        assertEquals(200.0, result.getTotalRefund());
        assertEquals(150.0, result.getProcessedRefund());
        assertEquals(1500.0, result.getNetEarnings()); // 1000 + 500
        
        verify(bookingGroupRepo).getEarningGroupByStatus(
                eq(1L), 
                eq(Arrays.asList(BookingStatus.CONFIRMED, BookingStatus.COMPLETED, BookingStatus.CANCELLED)),
                eq(from), 
                eq(to));
        verify(hotelRefundRepo).sumRefundByStatusHotelIdInRange(eq(1L), eq(RefundStatus.COMPLETED), eq(from), eq(to));
    }

    @Test
    void getEarningSummary_NullRefundAmount() {
        // Arrange
        LocalDate from = LocalDate.now().minusDays(30);
        LocalDate to = LocalDate.now();
        
        when(bookingGroupRepo.getEarningGroupByStatus(
                eq(1L), 
                eq(Arrays.asList(BookingStatus.CONFIRMED, BookingStatus.COMPLETED, BookingStatus.CANCELLED)),
                eq(from), 
                eq(to)))
                .thenReturn(Arrays.asList(
                        new Object[]{BookingStatus.CONFIRMED, 1000.0},
                        new Object[]{BookingStatus.COMPLETED, 500.0}
                ));
        when(hotelRefundRepo.sumRefundByStatusHotelIdInRange(eq(1L), eq(RefundStatus.COMPLETED), eq(from), eq(to)))
                .thenReturn(null);

        // Act
        HotelEarningSummaryDTO result = hotelAnalyticsService.getEarningSummary(1L, from, to);

        // Assert
        assertNotNull(result);
        assertEquals(1500.0, result.getTotalIncome()); // 1000 + 500
        assertEquals(0.0, result.getTotalRefund());
        assertEquals(0.0, result.getProcessedRefund());
        assertEquals(1500.0, result.getNetEarnings()); // 1000 + 500
        
        verify(bookingGroupRepo).getEarningGroupByStatus(
                eq(1L), 
                eq(Arrays.asList(BookingStatus.CONFIRMED, BookingStatus.COMPLETED, BookingStatus.CANCELLED)),
                eq(from), 
                eq(to));
        verify(hotelRefundRepo).sumRefundByStatusHotelIdInRange(eq(1L), eq(RefundStatus.COMPLETED), eq(from), eq(to));
    }

    @Test
    void getNetEarningsByMonth_Success() {
        // Arrange
        int year = 2024;
        
        when(bookingGroupRepo.getMonthlyBookingIncome(eq(1L), eq(year)))
                .thenReturn(Arrays.asList(
                        new Object[]{1, 1000.0},
                        new Object[]{2, 1500.0},
                        new Object[]{3, 2000.0}
                ));

        // Act
        List<MonthlyEarningDto> result = hotelAnalyticsService.getNetEarningsByMonth(1L, year);

        // Assert
        assertNotNull(result);
        assertEquals(12, result.size()); // Should return all 12 months
        
        // Check specific months
        assertEquals(1000.0, result.get(0).getNetEarnings()); // January (index 0)
        assertEquals(1500.0, result.get(1).getNetEarnings()); // February (index 1)
        assertEquals(2000.0, result.get(2).getNetEarnings()); // March (index 2)
        
        // Check months with no data should have 0.0
        assertEquals(0.0, result.get(3).getNetEarnings()); // April (index 3)
        
        verify(bookingGroupRepo).getMonthlyBookingIncome(eq(1L), eq(year));
    }

    @Test
    void getNetEarningsByMonth_EmptyData() {
        // Arrange
        int year = 2024;
        
        when(bookingGroupRepo.getMonthlyBookingIncome(eq(1L), eq(year)))
                .thenReturn(Arrays.asList());

        // Act
        List<MonthlyEarningDto> result = hotelAnalyticsService.getNetEarningsByMonth(1L, year);

        // Assert
        assertNotNull(result);
        assertEquals(12, result.size()); // Should return all 12 months
        
        // All months should have 0.0 earnings
        for (MonthlyEarningDto month : result) {
            assertEquals(0.0, month.getNetEarnings());
        }
        
        verify(bookingGroupRepo).getMonthlyBookingIncome(eq(1L), eq(year));
    }
} 