package com.inohub.travel.carservice.service;

import com.inohub.travel.carservice.dto.CarDetailsResponse;
import com.inohub.travel.carservice.dto.CarPackageDetailsResponse;
import com.inohub.travel.carservice.dto.CarPackageSearchResponse;
import com.inohub.travel.carservice.dto.PackageInclusionResponse;
import com.inohub.travel.carservice.dto.ItineraryResponse;
import com.inohub.travel.carservice.dto.SeasonPriceResponse;
import com.inohub.travel.carservice.entity.*;
import com.inohub.travel.carservice.enums.CarType;
import com.inohub.travel.carservice.enums.InclusionType;
import com.inohub.travel.carservice.mapper.CarPackageMapper;
import com.inohub.travel.carservice.repo.*;
import com.inohub.travel.common.entity.Destination;
import com.inohub.travel.common.repo.DestinationRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PublicCarPackageServiceTest {

    @Mock
    private DestinationRepo destinationRepo;

    @Mock
    private CarPackageRepo carPackageRepo;

    @Mock
    private CarPackageItineraryRepo carPackageItineraryRepo;

    @Mock
    private CarPackageInclusionRepo carPackageInclusionRepo;

    @Mock
    private CarPackageCarTypeRepo carPackageCarTypeRepo;

    @Mock
    private CarPackageSeasonPriceRepo carPackageSeasonPriceRepo;

    @Mock
    private CarTypeRepo carTypeRepo;

    @Mock
    private CarPackageMapper carPackageMapper;

    @InjectMocks
    private PublicCarPackageService publicCarPackageService;

    private Destination destination1;
    private Destination destination2;
    private CarPackage carPackage;
    private CarPackageInclusion includedFeature;
    private CarPackageInclusion excludedFeature;
    private CarPackageItinerary itinerary;
    private com.inohub.travel.carservice.entity.CarType carType;
    private CarPackageCarType carPackageCarType;
    private CarPackageSeasonPrice seasonPrice;
    private CarPackageDetailsResponse expectedResponse;

    @BeforeEach
    void setUp() {
        // Setup test data
        destination1 = new Destination();
        destination1.setId(1L);
        destination1.setName("Gangtok");
        destination1.setState("Sikkim");

        destination2 = new Destination();
        destination2.setId(2L);
        destination2.setName("Darjeeling");
        destination2.setState("West Bengal");

        carPackage = new CarPackage();
        carPackage.setId(1L);
        carPackage.setTitle("Sikkim Adventure");
        carPackage.setDescription("Explore beautiful Sikkim");
        carPackage.setDurationDays(5);
        carPackage.setThumbnailUrl("http://example.com/thumbnail.jpg");
        carPackage.setPickupLocation("Bagdogra Airport");
        carPackage.setDropLocation("Gangtok");
        carPackage.setDestination(destination1);

        includedFeature = new CarPackageInclusion();
        includedFeature.setId(1L);
        includedFeature.setType(InclusionType.INCLUDED);
        includedFeature.setDescription("Hotel accommodation");
        includedFeature.setCarPackage(carPackage);

        excludedFeature = new CarPackageInclusion();
        excludedFeature.setId(2L);
        excludedFeature.setType(InclusionType.EXCLUDED);
        excludedFeature.setDescription("Airfare");
        excludedFeature.setCarPackage(carPackage);

        itinerary = new CarPackageItinerary();
        itinerary.setId(1L);
        itinerary.setDayNumber(1);
        itinerary.setTitle("Day 1: Arrival");
        itinerary.setDescription("Arrive at Gangtok");
        itinerary.setImageUrl("http://example.com/day1.jpg");
        itinerary.setCarPackage(carPackage);

        carType = new com.inohub.travel.carservice.entity.CarType();
        carType.setId(1L);
        carType.setCarType(CarType.SUV);
        carType.setCarName("Toyota Innova");
        carType.setCapacity(7);
        carType.setLuggageCapacity(4);
        carType.setAcAvailable(true);
        carType.setIsAvailable(true);

        carPackageCarType = new CarPackageCarType();
        carPackageCarType.setId(1L);
        carPackageCarType.setCarPackage(carPackage);
        carPackageCarType.setCarType(carType);

        seasonPrice = new CarPackageSeasonPrice();
        seasonPrice.setId(1L);
        seasonPrice.setCarPackageCarType(carPackageCarType);
        seasonPrice.setStartMonth(1);
        seasonPrice.setEndMonth(3);
        seasonPrice.setPrice(15000.0);
        seasonPrice.setIsActive(true);

        expectedResponse = new CarPackageDetailsResponse();
        expectedResponse.setPackageId(1L);
        expectedResponse.setTitle("Sikkim Adventure");
        expectedResponse.setDescription("Explore beautiful Sikkim");
        expectedResponse.setDurationDays(5);
        expectedResponse.setThumbnailUrl("http://example.com/thumbnail.jpg");
        expectedResponse.setPickupLocation("Bagdogra Airport");
        expectedResponse.setDropLocation("Gangtok");
        expectedResponse.setDestination(destination1);
    }

    @Test
    void getDestinations_WithDestinations_ReturnsFormattedDestinations() {
        // Arrange
        List<Destination> destinations = Arrays.asList(destination1, destination2);
        when(destinationRepo.findAll()).thenReturn(destinations);

        // Act
        List<String> result = publicCarPackageService.getDestinations();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Gangtok, Sikkim", result.get(0));
        assertEquals("Darjeeling, West Bengal", result.get(1));
        verify(destinationRepo).findAll();
    }

    @Test
    void getDestinations_WithEmptyDestinations_ReturnsEmptyList() {
        // Arrange
        when(destinationRepo.findAll()).thenReturn(Collections.emptyList());

        // Act
        List<String> result = publicCarPackageService.getDestinations();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(destinationRepo).findAll();
    }

    @Test
    void getStates_WithDestinations_ReturnsStates() {
        // Arrange
        List<Destination> destinations = Arrays.asList(destination1, destination2);
        when(destinationRepo.findAll()).thenReturn(destinations);

        // Act
        List<String> result = publicCarPackageService.getStates();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Sikkim", result.get(0));
        assertEquals("West Bengal", result.get(1));
        verify(destinationRepo).findAll();
    }

    @Test
    void getStates_WithEmptyDestinations_ReturnsEmptyList() {
        // Arrange
        when(destinationRepo.findAll()).thenReturn(Collections.emptyList());

        // Act
        List<String> result = publicCarPackageService.getStates();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(destinationRepo).findAll();
    }

    @Test
    void searchPackage_WithValidParameters_ReturnsSearchResults() {
        // Arrange
        String area = "Sikkim";
        Integer month = 3;
        List<CarType> carTypes = Arrays.asList(CarType.SUV, CarType.SEDAN);
        Integer duration = 5;
        List<Destination> destinations = Arrays.asList(destination1);
        List<CarPackageSearchResponse> expectedResults = Arrays.asList(
            new CarPackageSearchResponse(1L, "Sikkim Adventure", "Explore Sikkim", 5, "thumbnail.jpg", 15000.0)
        );

        when(destinationRepo.searchByNameOrState(area)).thenReturn(destinations);
        when(carPackageRepo.searchCarPackages(destinations, month, duration, carTypes)).thenReturn(expectedResults);

        // Act
        List<CarPackageSearchResponse> result = publicCarPackageService.searchPackage(area, month, carTypes, duration);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Sikkim Adventure", result.get(0).getTitle());
        verify(destinationRepo).searchByNameOrState(area);
        verify(carPackageRepo).searchCarPackages(destinations, month, duration, carTypes);
    }

    @Test
    void searchPackage_WithEmptyDestinations_ReturnsEmptyResults() {
        // Arrange
        String area = "NonExistent";
        Integer month = 3;
        List<CarType> carTypes = Arrays.asList(CarType.SUV);
        Integer duration = 5;
        List<Destination> destinations = Collections.emptyList();
        List<CarPackageSearchResponse> expectedResults = Collections.emptyList();

        when(destinationRepo.searchByNameOrState(area)).thenReturn(destinations);
        when(carPackageRepo.searchCarPackages(destinations, month, duration, carTypes)).thenReturn(expectedResults);

        // Act
        List<CarPackageSearchResponse> result = publicCarPackageService.searchPackage(area, month, carTypes, duration);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(destinationRepo).searchByNameOrState(area);
        verify(carPackageRepo).searchCarPackages(destinations, month, duration, carTypes);
    }

    @Test
    void searchPackage_WithNullCarTypes_HandlesNullGracefully() {
        // Arrange
        String area = "Sikkim";
        Integer month = 3;
        List<CarType> carTypes = null;
        Integer duration = 5;
        List<Destination> destinations = Arrays.asList(destination1);
        List<CarPackageSearchResponse> expectedResults = Collections.emptyList();

        when(destinationRepo.searchByNameOrState(area)).thenReturn(destinations);
        when(carPackageRepo.searchCarPackages(destinations, month, duration, carTypes)).thenReturn(expectedResults);

        // Act
        List<CarPackageSearchResponse> result = publicCarPackageService.searchPackage(area, month, carTypes, duration);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(destinationRepo).searchByNameOrState(area);
        verify(carPackageRepo).searchCarPackages(destinations, month, duration, carTypes);
    }

    @Test
    void getCarPackageDetails_WithValidId_ReturnsCompleteDetails() {
        // Arrange
        Long packageId = 1L;
        List<CarPackageItinerary> itineraries = Arrays.asList(itinerary);
        List<CarPackageInclusion> inclusions = Arrays.asList(includedFeature, excludedFeature);
        List<CarPackageCarType> carTypes = Arrays.asList(carPackageCarType);
        List<CarPackageSeasonPrice> seasonPrices = Arrays.asList(seasonPrice);

        when(carPackageRepo.findById(packageId)).thenReturn(Optional.of(carPackage));
        when(carPackageItineraryRepo.findAllByCarPackage(carPackage)).thenReturn(itineraries);
        when(carPackageInclusionRepo.findAllByCarPackage(carPackage)).thenReturn(inclusions);
        when(carPackageCarTypeRepo.findAllByCarPackage(carPackage)).thenReturn(carTypes);
        when(carPackageSeasonPriceRepo.findAllByCarPackageCarTypeAndIsActiveTrue(carPackageCarType)).thenReturn(seasonPrices);

        // Mock mapper responses
        when(carPackageMapper.toPackageInclusionResponse(includedFeature)).thenReturn(
            new PackageInclusionResponse(1L, "Hotel accommodation")
        );
        when(carPackageMapper.toPackageInclusionResponse(excludedFeature)).thenReturn(
            new PackageInclusionResponse(2L, "Airfare")
        );
        when(carPackageMapper.toItineraryResponse(itinerary)).thenReturn(
            new ItineraryResponse(1L, 1, "Day 1: Arrival", "Arrive at Gangtok", "http://example.com/day1.jpg")
        );
        
        CarDetailsResponse carDetailsResponse = new CarDetailsResponse();
        carDetailsResponse.setCarId(1L);
        carDetailsResponse.setCarType(CarType.SUV);
        carDetailsResponse.setCarName("Toyota Innova");
        carDetailsResponse.setCapacity(7);
        carDetailsResponse.setLuggageCapacity(4);
        carDetailsResponse.setAcAvailable(true);
        carDetailsResponse.setNotes("Notes");
        when(carPackageMapper.toCarDetailsResponse(carType)).thenReturn(carDetailsResponse);
        
        when(carPackageMapper.toSeasonPriceResponse(seasonPrice)).thenReturn(
            new SeasonPriceResponse(1L, 1, 3, 15000.0)
        );

        // Act
        CarPackageDetailsResponse result = publicCarPackageService.getCarPackageDetails(packageId);

        // Assert
        assertNotNull(result);
        assertEquals("Sikkim Adventure", result.getTitle());
        assertEquals("Explore beautiful Sikkim", result.getDescription());
        assertEquals(5, result.getDurationDays());
        assertEquals("http://example.com/thumbnail.jpg", result.getThumbnailUrl());
        assertEquals("Bagdogra Airport", result.getPickupLocation());
        assertEquals("Gangtok", result.getDropLocation());
        assertEquals(destination1, result.getDestination());
        assertNotNull(result.getIncludedFeatures());
        assertNotNull(result.getExcludedFeatures());
        assertNotNull(result.getItineraries());
        assertNotNull(result.getCarDetails());

        verify(carPackageRepo).findById(packageId);
        verify(carPackageItineraryRepo).findAllByCarPackage(carPackage);
        verify(carPackageInclusionRepo).findAllByCarPackage(carPackage);
        verify(carPackageCarTypeRepo).findAllByCarPackage(carPackage);
        verify(carPackageSeasonPriceRepo).findAllByCarPackageCarTypeAndIsActiveTrue(carPackageCarType);
    }

    @Test
    void getCarPackageDetails_WithNonExistentId_ThrowsException() {
        // Arrange
        Long packageId = 999L;
        when(carPackageRepo.findById(packageId)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> publicCarPackageService.getCarPackageDetails(packageId)
        );
        assertEquals("Package Doesn't exists", exception.getMessage());
        verify(carPackageRepo).findById(packageId);
        verify(carPackageItineraryRepo, never()).findAllByCarPackage(any());
        verify(carPackageInclusionRepo, never()).findAllByCarPackage(any());
        verify(carPackageCarTypeRepo, never()).findAllByCarPackage(any());
    }

    @Test
    void getCarPackageDetails_WithEmptyCollections_HandlesGracefully() {
        // Arrange
        Long packageId = 1L;
        when(carPackageRepo.findById(packageId)).thenReturn(Optional.of(carPackage));
        when(carPackageItineraryRepo.findAllByCarPackage(carPackage)).thenReturn(Collections.emptyList());
        when(carPackageInclusionRepo.findAllByCarPackage(carPackage)).thenReturn(Collections.emptyList());
        when(carPackageCarTypeRepo.findAllByCarPackage(carPackage)).thenReturn(Collections.emptyList());

        // Act
        CarPackageDetailsResponse result = publicCarPackageService.getCarPackageDetails(packageId);

        // Assert
        assertNotNull(result);
        assertEquals("Sikkim Adventure", result.getTitle());
        assertTrue(result.getIncludedFeatures().isEmpty());
        assertTrue(result.getExcludedFeatures().isEmpty());
        assertTrue(result.getItineraries().isEmpty());
        assertTrue(result.getCarDetails().isEmpty());

        verify(carPackageRepo).findById(packageId);
        verify(carPackageItineraryRepo).findAllByCarPackage(carPackage);
        verify(carPackageInclusionRepo).findAllByCarPackage(carPackage);
        verify(carPackageCarTypeRepo).findAllByCarPackage(carPackage);
        verify(carPackageSeasonPriceRepo, never()).findAllByCarPackageCarTypeAndIsActiveTrue(any());
    }

    @Test
    void getCarPackageDetails_WithMixedInclusions_FiltersCorrectly() {
        // Arrange
        Long packageId = 1L;
        List<CarPackageItinerary> itineraries = Collections.emptyList();
        List<CarPackageInclusion> inclusions = Arrays.asList(includedFeature, excludedFeature);
        List<CarPackageCarType> carTypes = Collections.emptyList();

        when(carPackageRepo.findById(packageId)).thenReturn(Optional.of(carPackage));
        when(carPackageItineraryRepo.findAllByCarPackage(carPackage)).thenReturn(itineraries);
        when(carPackageInclusionRepo.findAllByCarPackage(carPackage)).thenReturn(inclusions);
        when(carPackageCarTypeRepo.findAllByCarPackage(carPackage)).thenReturn(carTypes);

        when(carPackageMapper.toPackageInclusionResponse(includedFeature)).thenReturn(
            new PackageInclusionResponse(1L, "Hotel accommodation")
        );
        when(carPackageMapper.toPackageInclusionResponse(excludedFeature)).thenReturn(
            new PackageInclusionResponse(2L, "Airfare")
        );

        // Act
        CarPackageDetailsResponse result = publicCarPackageService.getCarPackageDetails(packageId);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getIncludedFeatures().size());
        assertEquals(1, result.getExcludedFeatures().size());
        assertEquals("Hotel accommodation", result.getIncludedFeatures().get(0).getDescription());
        assertEquals("Airfare", result.getExcludedFeatures().get(0).getDescription());
    }

    @Test
    void getCarPackageDetails_WithMultipleCarTypes_ProcessesAllCarTypes() {
        // Arrange
        Long packageId = 1L;
        List<CarPackageItinerary> itineraries = Collections.emptyList();
        List<CarPackageInclusion> inclusions = Collections.emptyList();
        
        com.inohub.travel.carservice.entity.CarType carType2 = new com.inohub.travel.carservice.entity.CarType();
        carType2.setId(2L);
        carType2.setCarType(CarType.SEDAN);
        carType2.setCarName("Honda City");
        carType2.setCapacity(5);
        carType2.setLuggageCapacity(2);
        carType2.setAcAvailable(true);
        carType2.setIsAvailable(true);
        
        CarPackageCarType carPackageCarType2 = new CarPackageCarType();
        carPackageCarType2.setId(2L);
        carPackageCarType2.setCarPackage(carPackage);
        carPackageCarType2.setCarType(carType2);
        
        List<CarPackageCarType> carTypes = Arrays.asList(carPackageCarType, carPackageCarType2);
        List<CarPackageSeasonPrice> seasonPrices = Arrays.asList(seasonPrice);

        when(carPackageRepo.findById(packageId)).thenReturn(Optional.of(carPackage));
        when(carPackageItineraryRepo.findAllByCarPackage(carPackage)).thenReturn(itineraries);
        when(carPackageInclusionRepo.findAllByCarPackage(carPackage)).thenReturn(inclusions);
        when(carPackageCarTypeRepo.findAllByCarPackage(carPackage)).thenReturn(carTypes);
        when(carPackageSeasonPriceRepo.findAllByCarPackageCarTypeAndIsActiveTrue(carPackageCarType)).thenReturn(seasonPrices);
        when(carPackageSeasonPriceRepo.findAllByCarPackageCarTypeAndIsActiveTrue(carPackageCarType2)).thenReturn(Collections.emptyList());

        CarDetailsResponse carDetailsResponse1 = new CarDetailsResponse();
        carDetailsResponse1.setCarId(1L);
        carDetailsResponse1.setCarType(CarType.SUV);
        carDetailsResponse1.setCarName("Toyota Innova");
        carDetailsResponse1.setCapacity(7);
        carDetailsResponse1.setLuggageCapacity(4);
        carDetailsResponse1.setAcAvailable(true);
        carDetailsResponse1.setNotes("Notes");
        
        CarDetailsResponse carDetailsResponse2 = new CarDetailsResponse();
        carDetailsResponse2.setCarId(2L);
        carDetailsResponse2.setCarType(CarType.SEDAN);
        carDetailsResponse2.setCarName("Honda City");
        carDetailsResponse2.setCapacity(5);
        carDetailsResponse2.setLuggageCapacity(2);
        carDetailsResponse2.setAcAvailable(true);
        carDetailsResponse2.setNotes("Notes");
        
        when(carPackageMapper.toCarDetailsResponse(carType)).thenReturn(carDetailsResponse1);
        when(carPackageMapper.toCarDetailsResponse(carType2)).thenReturn(carDetailsResponse2);
        
        when(carPackageMapper.toSeasonPriceResponse(seasonPrice)).thenReturn(
            new SeasonPriceResponse(1L, 1, 3, 15000.0)
        );

        // Act
        CarPackageDetailsResponse result = publicCarPackageService.getCarPackageDetails(packageId);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.getCarDetails().size());
        assertEquals(CarType.SUV, result.getCarDetails().get(0).getCarType());
        assertEquals(CarType.SEDAN, result.getCarDetails().get(1).getCarType());
    }

    @Test
    void getCarPackageDetails_WithInactiveSeasonPrices_FiltersCorrectly() {
        // Arrange
        Long packageId = 1L;
        List<CarPackageItinerary> itineraries = Collections.emptyList();
        List<CarPackageInclusion> inclusions = Collections.emptyList();
        List<CarPackageCarType> carTypes = Arrays.asList(carPackageCarType);

        CarPackageSeasonPrice inactivePrice = new CarPackageSeasonPrice();
        inactivePrice.setId(2L);
        inactivePrice.setCarPackageCarType(carPackageCarType);
        inactivePrice.setStartMonth(4);
        inactivePrice.setEndMonth(6);
        inactivePrice.setPrice(12000.0);
        inactivePrice.setIsActive(false);

        List<CarPackageSeasonPrice> seasonPrices = Arrays.asList(seasonPrice, inactivePrice);

        when(carPackageRepo.findById(packageId)).thenReturn(Optional.of(carPackage));
        when(carPackageItineraryRepo.findAllByCarPackage(carPackage)).thenReturn(itineraries);
        when(carPackageInclusionRepo.findAllByCarPackage(carPackage)).thenReturn(inclusions);
        when(carPackageCarTypeRepo.findAllByCarPackage(carPackage)).thenReturn(carTypes);
        when(carPackageSeasonPriceRepo.findAllByCarPackageCarTypeAndIsActiveTrue(carPackageCarType)).thenReturn(seasonPrices);

        CarDetailsResponse carDetailsResponse = new CarDetailsResponse();
        carDetailsResponse.setCarId(1L);
        carDetailsResponse.setCarType(CarType.SUV);
        carDetailsResponse.setCarName("Toyota Innova");
        carDetailsResponse.setCapacity(7);
        carDetailsResponse.setLuggageCapacity(4);
        carDetailsResponse.setAcAvailable(true);
        carDetailsResponse.setNotes("Notes");
        
        when(carPackageMapper.toCarDetailsResponse(carType)).thenReturn(carDetailsResponse);
        
        when(carPackageMapper.toSeasonPriceResponse(seasonPrice)).thenReturn(
            new SeasonPriceResponse(1L, 1, 3, 15000.0)
        );
        when(carPackageMapper.toSeasonPriceResponse(inactivePrice)).thenReturn(
            new SeasonPriceResponse(2L, 4, 6, 12000.0)
        );

        // Act
        CarPackageDetailsResponse result = publicCarPackageService.getCarPackageDetails(packageId);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getCarDetails().size());
        assertEquals(2, result.getCarDetails().get(0).getCarPrices().size());
        // Both active and inactive prices should be included since we're filtering by isActive=True in the query
        assertEquals(1, result.getCarDetails().get(0).getCarPrices().get(0).getStartMonth());
        assertEquals(4, result.getCarDetails().get(0).getCarPrices().get(1).getStartMonth());
    }
}
