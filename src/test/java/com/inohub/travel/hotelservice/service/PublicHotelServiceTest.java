package com.inohub.travel.hotelservice.service;

import com.inohub.travel.common.dto.PaginatedResponse;
import com.inohub.travel.common.entity.Location;
import com.inohub.travel.common.exception.InvalidRequestException;
import com.inohub.travel.common.repo.LocationRepo;
import com.inohub.travel.hotelservice.dto.HotelSearchResultDTO;
import com.inohub.travel.hotelservice.dto.PublicHotelResponseDTO;
import com.inohub.travel.hotelservice.dto.RoomResponseDTO;
import com.inohub.travel.hotelservice.entity.Hotel;
import com.inohub.travel.hotelservice.entity.HotelTag;
import com.inohub.travel.hotelservice.entity.Room;
import com.inohub.travel.hotelservice.mapper.HotelMapper;
import com.inohub.travel.hotelservice.mapper.RoomMapper;
import com.inohub.travel.hotelservice.repo.HotelRepo;
import com.inohub.travel.hotelservice.repo.RoomBookingLedgeV2rRepo;
import com.inohub.travel.hotelservice.repo.RoomRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PublicHotelServiceTest {

    @Mock
    private HotelRepo hotelRepo;

    @Mock
    private LocationRepo locationRepo;

    @Mock
    private RoomRepo roomRepo;

    @Mock
    private RoomBookingLedgeV2rRepo roomBookingLedgerRepo;

    @Mock
    private HotelMapper hotelMapper;

    @Mock
    private RoomMapper roomMapper;

    @InjectMocks
    private PublicHotelService publicHotelService;

    private Location testLocation;
    private Hotel testHotel;
    private Room testRoom;
    private HotelSearchResultDTO testHotelSearchResultDTO;
    private PublicHotelResponseDTO testPublicHotelResponseDTO;
    private RoomResponseDTO testRoomResponseDTO;

    @BeforeEach
    void setUp() {
        // Setup test location
        testLocation = new Location();
        testLocation.setId(1L);
        testLocation.setState("Test State");
        testLocation.setDistrict("Test District");
        testLocation.setCity("Test City");
        testLocation.setArea("Test Area");
        testLocation.setPincode("123456");

        // Setup test hotel
        testHotel = new Hotel();
        testHotel.setId(1L);
        testHotel.setName("Test Hotel");
        testHotel.setLocation(testLocation);
        testHotel.setAbout("Test Hotel Description");
        testHotel.setAddress("Test Address");

        // Setup test room
        testRoom = new Room();
        testRoom.setId(1L);
        testRoom.setHotel(testHotel);
        testRoom.setPricePerNight(BigDecimal.valueOf(100.0));
        testRoom.setTotalRooms(5);

        testHotel.setRooms(Arrays.asList(testRoom));

        // Setup test tags
        HotelTag tag1 = new HotelTag();
        tag1.setId(1L);
        tag1.setName("Luxury");
        HotelTag tag2 = new HotelTag();
        tag2.setId(2L);
        tag2.setName("Business");
        testHotel.setTags(new HashSet<>(Arrays.asList(tag1, tag2)));

        // Setup DTOs
        testHotelSearchResultDTO = new HotelSearchResultDTO();
        testHotelSearchResultDTO.setId(1L);
        testHotelSearchResultDTO.setName("Test Hotel");
        testHotelSearchResultDTO.setStartingPrice(100.0);

        testPublicHotelResponseDTO = new PublicHotelResponseDTO();
        testPublicHotelResponseDTO.setId(1L);
        testPublicHotelResponseDTO.setName("Test Hotel");

        testRoomResponseDTO = new RoomResponseDTO();
        testRoomResponseDTO.setId(1L);
        testRoomResponseDTO.setPricePerNight(100.0);
        testRoomResponseDTO.setTotalRooms(5);
    }

    @Test
    void searchHotels_Success() {
        // Arrange
        LocalDate checkIn = LocalDate.now().plusDays(1);
        LocalDate checkOut = LocalDate.now().plusDays(3);
        String locationKeyword = "Test City";
        int requiredRooms = 2;
        Double minPrice = 50.0;
        Double maxPrice = 200.0;
        List<String> tags = Arrays.asList("Luxury");
        List<String> amenities = Arrays.asList("WiFi");
        Pageable pageable = PageRequest.of(0, 10);

        List<Location> matchedLocations = Arrays.asList(testLocation);
        Page<Hotel> hotelPage = new PageImpl<>(Arrays.asList(testHotel), pageable, 1);

        when(locationRepo.findMatchingLocations(locationKeyword.toLowerCase())).thenReturn(matchedLocations);
        when(hotelRepo.findHotelsWithAvailability(
                eq(matchedLocations), eq(checkIn), eq(checkOut), eq(requiredRooms),
                eq(minPrice), eq(maxPrice), eq(tags), eq(amenities), eq(pageable)))
                .thenReturn(hotelPage);
        when(hotelMapper.toHotelSearchResultDTO(testHotel)).thenReturn(testHotelSearchResultDTO);

        // Act
        PaginatedResponse<HotelSearchResultDTO> result = publicHotelService.searchHotels(
                locationKeyword, checkIn, checkOut, requiredRooms, minPrice, maxPrice, tags, amenities, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(0, result.getPageNumber());
        assertEquals(10, result.getPageSize());
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getTotalPages());
        assertTrue(result.isLast());
        verify(locationRepo).findMatchingLocations(locationKeyword.toLowerCase());
        verify(hotelRepo).findHotelsWithAvailability(
                eq(matchedLocations), eq(checkIn), eq(checkOut), eq(requiredRooms),
                eq(minPrice), eq(maxPrice), eq(tags), eq(amenities), eq(pageable));
    }

    @Test
    void searchHotels_InvalidDates_ThrowsException() {
        // Arrange
        LocalDate checkIn = LocalDate.now().minusDays(1); // Past date
        LocalDate checkOut = LocalDate.now().plusDays(1);
        String locationKeyword = "Test City";
        Pageable pageable = PageRequest.of(0, 10);

        // Act & Assert
        assertThrows(InvalidRequestException.class, () -> {
            publicHotelService.searchHotels(locationKeyword, checkIn, checkOut, 2, null, null, null, null, pageable);
        });
        verifyNoInteractions(locationRepo, hotelRepo);
    }

    @Test
    void searchHotels_CheckInAfterCheckOut_ThrowsException() {
        // Arrange
        LocalDate checkIn = LocalDate.now().plusDays(3);
        LocalDate checkOut = LocalDate.now().plusDays(1);
        String locationKeyword = "Test City";
        Pageable pageable = PageRequest.of(0, 10);

        // Act & Assert
        assertThrows(InvalidRequestException.class, () -> {
            publicHotelService.searchHotels(locationKeyword, checkIn, checkOut, 2, null, null, null, null, pageable);
        });
        verifyNoInteractions(locationRepo, hotelRepo);
    }

    @Test
    void searchHotels_CheckInEqualsCheckOut_ThrowsException() {
        // Arrange
        LocalDate checkIn = LocalDate.now().plusDays(1);
        LocalDate checkOut = LocalDate.now().plusDays(1);
        String locationKeyword = "Test City";
        Pageable pageable = PageRequest.of(0, 10);

        // Act & Assert
        assertThrows(InvalidRequestException.class, () -> {
            publicHotelService.searchHotels(locationKeyword, checkIn, checkOut, 2, null, null, null, null, pageable);
        });
        verifyNoInteractions(locationRepo, hotelRepo);
    }

    @Test
    void searchHotels_InvalidRequiredRooms_ThrowsException() {
        // Arrange
        LocalDate checkIn = LocalDate.now().plusDays(1);
        LocalDate checkOut = LocalDate.now().plusDays(3);
        String locationKeyword = "Test City";
        Pageable pageable = PageRequest.of(0, 10);

        // Act & Assert
        assertThrows(InvalidRequestException.class, () -> {
            publicHotelService.searchHotels(locationKeyword, checkIn, checkOut, 0, null, null, null, null, pageable);
        });
        verifyNoInteractions(locationRepo, hotelRepo);
    }

    @Test
    void searchHotels_EmptyLocationKeyword_ThrowsException() {
        // Arrange
        LocalDate checkIn = LocalDate.now().plusDays(1);
        LocalDate checkOut = LocalDate.now().plusDays(3);
        String locationKeyword = "";
        Pageable pageable = PageRequest.of(0, 10);

        // Act & Assert
        assertThrows(InvalidRequestException.class, () -> {
            publicHotelService.searchHotels(locationKeyword, checkIn, checkOut, 2, null, null, null, null, pageable);
        });
        verifyNoInteractions(locationRepo, hotelRepo);
    }

    @Test
    void searchHotels_NoMatchingLocations_ReturnsEmptyResult() {
        // Arrange
        LocalDate checkIn = LocalDate.now().plusDays(1);
        LocalDate checkOut = LocalDate.now().plusDays(3);
        String locationKeyword = "NonExistentCity";
        Pageable pageable = PageRequest.of(0, 10);

        when(locationRepo.findMatchingLocations(locationKeyword.toLowerCase())).thenReturn(Arrays.asList());

        // Act
        PaginatedResponse<HotelSearchResultDTO> result = publicHotelService.searchHotels(
                locationKeyword, checkIn, checkOut, 2, null, null, null, null, pageable);

        // Assert
        assertNotNull(result);
        assertTrue(result.getContent().isEmpty());
        assertEquals(0, result.getTotalElements());
        verify(locationRepo).findMatchingLocations(locationKeyword.toLowerCase());
        verifyNoInteractions(hotelRepo);
    }

    @Test
    void getHotelById_Success() {
        // Arrange
        Long hotelId = 1L;
        LocalDate checkIn = LocalDate.now().plusDays(1);
        LocalDate checkOut = LocalDate.now().plusDays(3);
        List<Room> rooms = Arrays.asList(testRoom);
        Map<Long, Integer> availableRoomCounts = new HashMap<>();
        availableRoomCounts.put(1L, 3);

        when(hotelRepo.findById(hotelId)).thenReturn(Optional.of(testHotel));
        when(roomRepo.findByHotelId(hotelId)).thenReturn(rooms);
        when(roomMapper.toDtoList(rooms)).thenReturn(Arrays.asList(testRoomResponseDTO));
        when(roomBookingLedgerRepo.findBookedCountsForRoomsInRange(anyList(), eq(checkIn), eq(checkOut.minusDays(1)), anyList()))
                .thenReturn(Arrays.asList());
        when(hotelMapper.toPublicHotelResponseDTO(testHotel)).thenReturn(testPublicHotelResponseDTO);

        // Act
        PublicHotelResponseDTO result = publicHotelService.getHotelById(hotelId, checkIn, checkOut);

        // Assert
        assertNotNull(result);
        verify(hotelRepo).findById(hotelId);
        verify(roomRepo).findByHotelId(hotelId);
        verify(roomMapper).toDtoList(rooms);
        verify(roomBookingLedgerRepo).findBookedCountsForRoomsInRange(anyList(), eq(checkIn), eq(checkOut.minusDays(1)), anyList());
    }

    @Test
    void getHotelById_HotelNotFound_ThrowsException() {
        // Arrange
        Long hotelId = 999L;
        LocalDate checkIn = LocalDate.now().plusDays(1);
        LocalDate checkOut = LocalDate.now().plusDays(3);

        when(hotelRepo.findById(hotelId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            publicHotelService.getHotelById(hotelId, checkIn, checkOut);
        });
        verify(hotelRepo).findById(hotelId);
        verifyNoMoreInteractions(roomRepo, roomMapper, roomBookingLedgerRepo);
    }

    @Test
    void getLocations_Success() {
        // Arrange
        List<Location> locations = Arrays.asList(testLocation);
        when(locationRepo.findAll()).thenReturn(locations);

        // Act
        List<String> result = publicHotelService.getLocations();

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.contains("Test City"));
        verify(locationRepo).findAll();
    }

    @Test
    void getLocations_EmptyList() {
        // Arrange
        when(locationRepo.findAll()).thenReturn(Arrays.asList());

        // Act
        List<String> result = publicHotelService.getLocations();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(locationRepo).findAll();
    }
} 