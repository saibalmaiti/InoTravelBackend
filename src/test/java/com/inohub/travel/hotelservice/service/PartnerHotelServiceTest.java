package com.inohub.travel.hotelservice.service;

import com.inohub.travel.common.entity.Location;
import com.inohub.travel.common.enums.PartnerStatus;
import com.inohub.travel.common.enums.Role;
import com.inohub.travel.common.exception.AmenityNotExsistException;
import com.inohub.travel.common.exception.HotelTagNotExsistException;
import com.inohub.travel.common.exception.ParnterNotVerifiedException;
import com.inohub.travel.common.exception.PartnerDoesNotExsistException;
import com.inohub.travel.common.repo.LocationRepo;
import com.inohub.travel.hotelservice.dto.CreateHotelRequest;
import com.inohub.travel.hotelservice.dto.HotelResponseDTO;
import com.inohub.travel.hotelservice.dto.LocationDTO;
import com.inohub.travel.hotelservice.dto.MediaDTO;
import com.inohub.travel.hotelservice.dto.NearbyAttractionDTO;
import com.inohub.travel.hotelservice.entity.Amenity;
import com.inohub.travel.hotelservice.entity.Hotel;
import com.inohub.travel.hotelservice.entity.HotelTag;
import com.inohub.travel.hotelservice.mapper.HotelMapper;
import com.inohub.travel.hotelservice.repo.AmenityRepo;
import com.inohub.travel.hotelservice.repo.HotelRepo;
import com.inohub.travel.hotelservice.repo.HotelTagRepo;
import com.inohub.travel.partnerservice.entity.Partner;
import com.inohub.travel.partnerservice.repository.PartnerRepository;
import com.inohub.travel.profileservice.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PartnerHotelServiceTest {

    @Mock
    private PartnerRepository partnerRepository;

    @Mock
    private LocationRepo locationRepo;

    @Mock
    private HotelTagRepo hotelTagRepo;

    @Mock
    private AmenityRepo amenityRepo;

    @Mock
    private HotelMapper hotelMapper;

    @Mock
    private HotelRepo hotelRepo;

    @InjectMocks
    private PartnerHotelService partnerHotelService;

    private User testUser;
    private Partner testPartner;
    private Location testLocation;
    private CreateHotelRequest createHotelRequest;
    private Hotel testHotel;
    private List<HotelTag> testTags;
    private List<Amenity> testAmenities;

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
        testHotel.setPartner(testPartner);
        testHotel.setLocation(testLocation);

        // Setup test tags
        HotelTag tag1 = new HotelTag();
        tag1.setId(1L);
        tag1.setName("Luxury");
        HotelTag tag2 = new HotelTag();
        tag2.setId(2L);
        tag2.setName("Business");
        testTags = Arrays.asList(tag1, tag2);

        // Setup test amenities
        Amenity amenity1 = new Amenity();
        amenity1.setId(1L);
        amenity1.setName("WiFi");
        Amenity amenity2 = new Amenity();
        amenity2.setId(2L);
        amenity2.setName("Parking");
        testAmenities = Arrays.asList(amenity1, amenity2);

        // Setup create hotel request
        LocationDTO locationDTO = new LocationDTO();
        locationDTO.setState("Test State");
        locationDTO.setDistrict("Test District");
        locationDTO.setCity("Test City");
        locationDTO.setArea("Test Area");
        locationDTO.setPincode("123456");

        createHotelRequest = new CreateHotelRequest();
        createHotelRequest.setName("Test Hotel");
        createHotelRequest.setAbout("Test Description");
        createHotelRequest.setAddress("Test Address");
        createHotelRequest.setLocation(locationDTO);
        createHotelRequest.setTagIds(Arrays.asList(1L, 2L));
        createHotelRequest.setAmenityIds(Arrays.asList(1L, 2L));
        createHotelRequest.setMedia(new MediaDTO());
        createHotelRequest.setNearbyAttractions(Arrays.asList(new NearbyAttractionDTO()));
    }

//    @Test
//    void createHotel_Success() {
//        // Arrange
//        when(partnerRepository.findById("test-uid")).thenReturn(Optional.of(testPartner));
//        when(locationRepo.findByStateAndDistrictAndCityAndAreaAndPincode(
//                anyString(), anyString(), anyString(), anyString(), anyString()))
//                .thenReturn(Optional.empty());
//        when(hotelMapper.toLocationEntity(any(LocationDTO.class))).thenReturn(testLocation);
//        when(locationRepo.save(any(Location.class))).thenReturn(testLocation);
//        when(hotelMapper.toHotelEntity(any(CreateHotelRequest.class))).thenReturn(testHotel);
//        when(hotelTagRepo.findAllById(anyList())).thenReturn(testTags);
//        when(amenityRepo.findAllById(anyList())).thenReturn(testAmenities);
//        when(hotelMapper.mapMedia(any(MediaDTO.class))).thenReturn(Arrays.asList());
//        when(hotelRepo.save(any(Hotel.class))).thenReturn(testHotel);
//
//        // Act
//        Long result = partnerHotelService.createHotel(createHotelRequest, "test-uid");
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(1L, result);
//        verify(partnerRepository).findById("test-uid");
//        verify(locationRepo).findByStateAndDistrictAndCityAndAreaAndPincode(
//                "Test State", "Test District", "Test City", "Test Area", "123456");
//        verify(hotelTagRepo).findAllById(Arrays.asList(1L, 2L));
//        verify(amenityRepo).findAllById(Arrays.asList(1L, 2L));
//        verify(hotelRepo).save(any(Hotel.class));
//    }

    @Test
    void createHotel_PartnerNotFound_ThrowsException() {
        // Arrange
        when(partnerRepository.findById("invalid-uid")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(PartnerDoesNotExsistException.class, () -> {
            partnerHotelService.createHotel(createHotelRequest, "invalid-uid");
        });
        verify(partnerRepository).findById("invalid-uid");
        verifyNoMoreInteractions(locationRepo, hotelTagRepo, amenityRepo, hotelRepo);
    }

    @Test
    void createHotel_PartnerNotApproved_ThrowsException() {
        // Arrange
        testPartner.setStatus(PartnerStatus.PENDING);
        when(partnerRepository.findById("test-uid")).thenReturn(Optional.of(testPartner));

        // Act & Assert
        assertThrows(ParnterNotVerifiedException.class, () -> {
            partnerHotelService.createHotel(createHotelRequest, "test-uid");
        });
        verify(partnerRepository).findById("test-uid");
        verifyNoMoreInteractions(locationRepo, hotelTagRepo, amenityRepo, hotelRepo);
    }

    @Test
    void createHotel_PartnerNotPartnerRole_ThrowsException() {
        // Arrange
        testUser.setRole(Role.USER);
        when(partnerRepository.findById("test-uid")).thenReturn(Optional.of(testPartner));

        // Act & Assert
        assertThrows(ParnterNotVerifiedException.class, () -> {
            partnerHotelService.createHotel(createHotelRequest, "test-uid");
        });
        verify(partnerRepository).findById("test-uid");
        verifyNoMoreInteractions(locationRepo, hotelTagRepo, amenityRepo, hotelRepo);
    }

//    @Test
//    void createHotel_ExistingLocation_Found() {
//        // Arrange
//        when(partnerRepository.findById("test-uid")).thenReturn(Optional.of(testPartner));
//        when(locationRepo.findByStateAndDistrictAndCityAndAreaAndPincode(
//                anyString(), anyString(), anyString(), anyString(), anyString()))
//                .thenReturn(Optional.of(testLocation));
//        when(hotelMapper.toHotelEntity(any(CreateHotelRequest.class))).thenReturn(testHotel);
//        when(hotelTagRepo.findAllById(anyList())).thenReturn(testTags);
//        when(amenityRepo.findAllById(anyList())).thenReturn(testAmenities);
//        when(hotelMapper.mapMedia(any(MediaDTO.class))).thenReturn(Arrays.asList());
//        when(hotelRepo.save(any(Hotel.class))).thenReturn(testHotel);
//
//        // Act
//        Long result = partnerHotelService.createHotel(createHotelRequest, "test-uid");
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(1L, result);
//        verify(locationRepo).findByStateAndDistrictAndCityAndAreaAndPincode(
//                "Test State", "Test District", "Test City", "Test Area", "123456");
//        verify(locationRepo, never()).save(any(Location.class));
//    }

    @Test
    void createHotel_HotelTagsNotFound_ThrowsException() {
        // Arrange
        when(partnerRepository.findById("test-uid")).thenReturn(Optional.of(testPartner));
        when(locationRepo.findByStateAndDistrictAndCityAndAreaAndPincode(
                anyString(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(Optional.empty());
        when(hotelMapper.toLocationEntity(any(LocationDTO.class))).thenReturn(testLocation);
        when(locationRepo.save(any(Location.class))).thenReturn(testLocation);
        when(hotelMapper.toHotelEntity(any(CreateHotelRequest.class))).thenReturn(testHotel);
        when(hotelTagRepo.findAllById(anyList())).thenReturn(Arrays.asList(testTags.get(0))); // Only one tag found

        // Act & Assert
        assertThrows(HotelTagNotExsistException.class, () -> {
            partnerHotelService.createHotel(createHotelRequest, "test-uid");
        });
        verify(hotelTagRepo).findAllById(Arrays.asList(1L, 2L));
        verifyNoMoreInteractions(amenityRepo, hotelRepo);
    }

    @Test
    void createHotel_AmenitiesNotFound_ThrowsException() {
        // Arrange
        when(partnerRepository.findById("test-uid")).thenReturn(Optional.of(testPartner));
        when(locationRepo.findByStateAndDistrictAndCityAndAreaAndPincode(
                anyString(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(Optional.empty());
        when(hotelMapper.toLocationEntity(any(LocationDTO.class))).thenReturn(testLocation);
        when(locationRepo.save(any(Location.class))).thenReturn(testLocation);
        when(hotelMapper.toHotelEntity(any(CreateHotelRequest.class))).thenReturn(testHotel);
        when(hotelTagRepo.findAllById(anyList())).thenReturn(testTags);
        when(amenityRepo.findAllById(anyList())).thenReturn(Arrays.asList(testAmenities.get(0))); // Only one amenity found

        // Act & Assert
        assertThrows(AmenityNotExsistException.class, () -> {
            partnerHotelService.createHotel(createHotelRequest, "test-uid");
        });
        verify(amenityRepo).findAllById(Arrays.asList(1L, 2L));
        verifyNoMoreInteractions(hotelRepo);
    }

    @Test
    void getHotelsByPartner_Success() {
        // Arrange
        List<Hotel> hotels = Arrays.asList(testHotel);
        when(hotelRepo.findByPartnerId("test-uid")).thenReturn(hotels);

        // Act
        List<HotelResponseDTO> result = partnerHotelService.getHotelsByPartner("test-uid");

        // Assert
        assertNotNull(result);
        verify(hotelRepo).findByPartnerId("test-uid");
    }

    @Test
    void getHotelsByPartner_EmptyList() {
        // Arrange
        when(hotelRepo.findByPartnerId("test-uid")).thenReturn(Arrays.asList());

        // Act
        List<HotelResponseDTO> result = partnerHotelService.getHotelsByPartner("test-uid");

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(hotelRepo).findByPartnerId("test-uid");
    }
} 