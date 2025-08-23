package com.inohub.travel.carservice.service;

import com.inohub.travel.carservice.dto.*;
import com.inohub.travel.carservice.entity.*;
import com.inohub.travel.carservice.enums.CarType;
import com.inohub.travel.carservice.enums.InclusionType;
import com.inohub.travel.carservice.mapper.CarPackageMapper;
import com.inohub.travel.carservice.repo.*;
import com.inohub.travel.common.entity.Destination;
import com.inohub.travel.common.exception.CarPackageCreationException;
import com.inohub.travel.common.exception.DuplicateCarPackageCarTypeException;
import com.inohub.travel.common.repo.DestinationRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminCarPackageServiceTest {

    @Mock
    private CarPackageRepo carPackageRepo;
    
    @Mock
    private CarPackageItineraryRepo carPackageItineraryRepo;
    
    @Mock
    private CarPackageInclusionRepo carPackageInclusionRepo;
    
    @Mock
    private CarTypeRepo carTypeRepo;
    
    @Mock
    private CarPackageCarTypeRepo carPackageCarTypeRepo;
    
    @Mock
    private CarPackageSeasonPriceRepo carPackageSeasonPriceRepo;
    
    @Mock
    private DestinationRepo destinationRepo;
    
    @Mock
    private CarPackageMapper carPackageMapper;

    @InjectMocks
    private AdminCarPackageService adminCarPackageService;

    private CreateCarPackageRequest validRequest;
    private CarPackage mockCarPackage;
    private Destination mockDestination;
    private com.inohub.travel.carservice.entity.CarType mockCarTypeEntity;
    private CarPackageCarType mockCarPackageCarType;

    @BeforeEach
    void setUp() {
        // Create valid request data
        validRequest = new CreateCarPackageRequest();
        validRequest.setTitle("Test Car Package");
        validRequest.setDescription("Test Description");
        validRequest.setDurationDays(3);
        validRequest.setThumbnailUrl("http://example.com/thumbnail.jpg");
        validRequest.setPickupLocation("Mumbai");
        validRequest.setDropLocation("Goa");
        
        // Set destination
        DestinationDTO destinationDTO = new DestinationDTO("Goa", "Maharashtra");
        validRequest.setDestination(destinationDTO);
        
        // Set itineraries
        List<ItineraryDTO> itineraries = Arrays.asList(
            new ItineraryDTO(1, "Day 1", "Day 1 Description", "http://example.com/day1.jpg"),
            new ItineraryDTO(2, "Day 2", "Day 2 Description", "http://example.com/day2.jpg"),
            new ItineraryDTO(3, "Day 3", "Day 3 Description", "http://example.com/day3.jpg")
        );
        validRequest.setItineraries(itineraries);
        
        // Set features
        validRequest.setIncludedFeatures(Arrays.asList("Fuel", "Driver"));
        validRequest.setExcludedFeatures(Arrays.asList("Food", "Accommodation"));
        
        // Set car details
        List<SeasonPriceDTO> seasonPrices = Arrays.asList(
            new SeasonPriceDTO(1, 6, 5000.0),
            new SeasonPriceDTO(7, 12, 6000.0)
        );
        
        CarTypeDTO carTypeDTO = new CarTypeDTO();
        carTypeDTO.setCarType(CarType.SUV);
        carTypeDTO.setCarName("Innova Crysta");
        carTypeDTO.setCapacity(7);
        carTypeDTO.setLuggageCapacity(3);
        carTypeDTO.setAcAvailable(true);
        carTypeDTO.setNotes("Comfortable SUV");
        carTypeDTO.setPrices(seasonPrices);
        
        validRequest.setCarDetails(Arrays.asList(carTypeDTO));
        
        // Mock entities
        mockCarPackage = new CarPackage();
        mockCarPackage.setId(1L);
        mockCarPackage.setTitle("Test Car Package");
        
        mockDestination = new Destination();
        mockDestination.setId(1L);
        mockDestination.setName("Goa");
        mockDestination.setState("Maharashtra");
        
        mockCarTypeEntity = new com.inohub.travel.carservice.entity.CarType();
        mockCarTypeEntity.setId(1L);
        mockCarTypeEntity.setCarType(CarType.SUV);
        mockCarTypeEntity.setCarName("Innova Crysta");
        
        mockCarPackageCarType = new CarPackageCarType();
        mockCarPackageCarType.setId(1L);
        mockCarPackageCarType.setCarPackage(mockCarPackage);
        mockCarPackageCarType.setCarType(mockCarTypeEntity);
    }

    @Test
    void testAddCarPackage_Success() {
        // Arrange
        when(carPackageMapper.toCarPackage(any(CreateCarPackageRequest.class))).thenReturn(mockCarPackage);
        when(destinationRepo.findByNameIgnoreCaseAndStateIgnoreCase(anyString(), anyString()))
            .thenReturn(Optional.empty());
        when(carPackageMapper.toDestinationDTO(any(DestinationDTO.class))).thenReturn(mockDestination);
        when(destinationRepo.save(any(Destination.class))).thenReturn(mockDestination);
        when(carPackageRepo.save(any(CarPackage.class))).thenReturn(mockCarPackage);
        
        when(carPackageMapper.toCarPackageItinerary(any(ItineraryDTO.class)))
            .thenReturn(new CarPackageItinerary());
        when(carPackageItineraryRepo.saveAll(anyList())).thenReturn(Arrays.asList(new CarPackageItinerary()));
        when(carPackageInclusionRepo.saveAll(anyList())).thenReturn(Arrays.asList(new CarPackageInclusion()));
        
        when(carTypeRepo.findByCarTypeAndCarNameIgnoreCase(any(), anyString()))
            .thenReturn(Optional.empty());
        when(carPackageMapper.toCarType(any(CarTypeDTO.class))).thenReturn(mockCarTypeEntity);
        when(carTypeRepo.save(any(com.inohub.travel.carservice.entity.CarType.class))).thenReturn(mockCarTypeEntity);
        when(carPackageCarTypeRepo.save(any(CarPackageCarType.class))).thenReturn(mockCarPackageCarType);
        
        when(carPackageMapper.toCarPackageSeasonPrice(any(SeasonPriceDTO.class)))
            .thenReturn(new CarPackageSeasonPrice());
        when(carPackageSeasonPriceRepo.saveAll(anyList())).thenReturn(Arrays.asList(new CarPackageSeasonPrice()));

        // Act
        assertDoesNotThrow(() -> adminCarPackageService.addCarPackage(validRequest));

        // Assert
        verify(carPackageRepo).save(any(CarPackage.class));
        verify(carPackageItineraryRepo).saveAll(anyList());
        verify(carPackageInclusionRepo).saveAll(anyList());
        verify(carTypeRepo).save(any(com.inohub.travel.carservice.entity.CarType.class));
        verify(carPackageCarTypeRepo).save(any(CarPackageCarType.class));
        verify(carPackageSeasonPriceRepo).saveAll(anyList());
    }

    @Test
    void testAddCarPackage_ExistingDestination() {
        // Arrange
        when(carPackageMapper.toCarPackage(any(CreateCarPackageRequest.class))).thenReturn(mockCarPackage);
        when(destinationRepo.findByNameIgnoreCaseAndStateIgnoreCase(anyString(), anyString()))
            .thenReturn(Optional.of(mockDestination));
        when(carPackageRepo.save(any(CarPackage.class))).thenReturn(mockCarPackage);
        
        when(carPackageMapper.toCarPackageItinerary(any(ItineraryDTO.class)))
            .thenReturn(new CarPackageItinerary());
        when(carPackageItineraryRepo.saveAll(anyList())).thenReturn(Arrays.asList(new CarPackageItinerary()));
        when(carPackageInclusionRepo.saveAll(anyList())).thenReturn(Arrays.asList(new CarPackageInclusion()));
        
        when(carTypeRepo.findByCarTypeAndCarNameIgnoreCase(any(), anyString()))
            .thenReturn(Optional.empty());
        when(carPackageMapper.toCarType(any(CarTypeDTO.class))).thenReturn(mockCarTypeEntity);
        when(carTypeRepo.save(any(com.inohub.travel.carservice.entity.CarType.class))).thenReturn(mockCarTypeEntity);
        when(carPackageCarTypeRepo.save(any(CarPackageCarType.class))).thenReturn(mockCarPackageCarType);
        
        when(carPackageMapper.toCarPackageSeasonPrice(any(SeasonPriceDTO.class)))
            .thenReturn(new CarPackageSeasonPrice());
        when(carPackageSeasonPriceRepo.saveAll(anyList())).thenReturn(Arrays.asList(new CarPackageSeasonPrice()));

        // Act
        assertDoesNotThrow(() -> adminCarPackageService.addCarPackage(validRequest));

        // Assert
        verify(destinationRepo, never()).save(any(Destination.class));
        verify(carPackageRepo).save(any(CarPackage.class));
    }

    @Test
    void testAddCarPackage_ExistingCarType() {
        // Arrange
        when(carPackageMapper.toCarPackage(any(CreateCarPackageRequest.class))).thenReturn(mockCarPackage);
        when(destinationRepo.findByNameIgnoreCaseAndStateIgnoreCase(anyString(), anyString()))
            .thenReturn(Optional.of(mockDestination));
        when(carPackageRepo.save(any(CarPackage.class))).thenReturn(mockCarPackage);
        
        when(carPackageMapper.toCarPackageItinerary(any(ItineraryDTO.class)))
            .thenReturn(new CarPackageItinerary());
        when(carPackageItineraryRepo.saveAll(anyList())).thenReturn(Arrays.asList(new CarPackageItinerary()));
        when(carPackageInclusionRepo.saveAll(anyList())).thenReturn(Arrays.asList(new CarPackageInclusion()));
        
        when(carTypeRepo.findByCarTypeAndCarNameIgnoreCase(any(), anyString()))
            .thenReturn(Optional.of(mockCarTypeEntity));
        when(carPackageCarTypeRepo.save(any(CarPackageCarType.class))).thenReturn(mockCarPackageCarType);
        
        when(carPackageMapper.toCarPackageSeasonPrice(any(SeasonPriceDTO.class)))
            .thenReturn(new CarPackageSeasonPrice());
        when(carPackageSeasonPriceRepo.saveAll(anyList())).thenReturn(Arrays.asList(new CarPackageSeasonPrice()));

        // Act
        assertDoesNotThrow(() -> adminCarPackageService.addCarPackage(validRequest));

        // Assert
        verify(carTypeRepo, never()).save(any(com.inohub.travel.carservice.entity.CarType.class));
        verify(carPackageCarTypeRepo).save(any(CarPackageCarType.class));
    }

    @Test
    void testAddCarPackage_DestinationSaveFailure_Recovery() {
        // Arrange
        when(carPackageMapper.toCarPackage(any(CreateCarPackageRequest.class))).thenReturn(mockCarPackage);
        
        // First call returns empty (destination not found), second call returns existing destination after save failure
        when(destinationRepo.findByNameIgnoreCaseAndStateIgnoreCase(anyString(), anyString()))
            .thenReturn(Optional.empty())
            .thenReturn(Optional.of(mockDestination));
        
        when(carPackageMapper.toDestinationDTO(any(DestinationDTO.class))).thenReturn(mockDestination);
        when(destinationRepo.save(any(Destination.class))).thenThrow(new DataIntegrityViolationException("Duplicate"));
        when(carPackageRepo.save(any(CarPackage.class))).thenReturn(mockCarPackage);
        
        when(carPackageMapper.toCarPackageItinerary(any(ItineraryDTO.class)))
            .thenReturn(new CarPackageItinerary());
        when(carPackageItineraryRepo.saveAll(anyList())).thenReturn(Arrays.asList(new CarPackageItinerary()));
        when(carPackageInclusionRepo.saveAll(anyList())).thenReturn(Arrays.asList(new CarPackageInclusion()));
        
        when(carTypeRepo.findByCarTypeAndCarNameIgnoreCase(any(), anyString()))
            .thenReturn(Optional.empty());
        when(carPackageMapper.toCarType(any(CarTypeDTO.class))).thenReturn(mockCarTypeEntity);
        when(carTypeRepo.save(any(com.inohub.travel.carservice.entity.CarType.class))).thenReturn(mockCarTypeEntity);
        when(carPackageCarTypeRepo.save(any(CarPackageCarType.class))).thenReturn(mockCarPackageCarType);
        
        when(carPackageMapper.toCarPackageSeasonPrice(any(SeasonPriceDTO.class)))
            .thenReturn(new CarPackageSeasonPrice());
        when(carPackageSeasonPriceRepo.saveAll(anyList())).thenReturn(Arrays.asList(new CarPackageSeasonPrice()));

        // Act
        assertDoesNotThrow(() -> adminCarPackageService.addCarPackage(validRequest));

        // Assert
        verify(destinationRepo).save(any(Destination.class));
        verify(carPackageRepo).save(any(CarPackage.class));
    }

    @Test
    void testAddCarPackage_CarTypeSaveFailure_Recovery() {
        // Arrange
        when(carPackageMapper.toCarPackage(any(CreateCarPackageRequest.class))).thenReturn(mockCarPackage);
        when(destinationRepo.findByNameIgnoreCaseAndStateIgnoreCase(anyString(), anyString()))
            .thenReturn(Optional.of(mockDestination));
        when(carPackageRepo.save(any(CarPackage.class))).thenReturn(mockCarPackage);
        
        when(carPackageMapper.toCarPackageItinerary(any(ItineraryDTO.class)))
            .thenReturn(new CarPackageItinerary());
        when(carPackageItineraryRepo.saveAll(anyList())).thenReturn(Arrays.asList(new CarPackageItinerary()));
        when(carPackageInclusionRepo.saveAll(anyList())).thenReturn(Arrays.asList(new CarPackageInclusion()));
        
        // First call returns empty (car type not found), second call returns existing car type after save failure
        when(carTypeRepo.findByCarTypeAndCarNameIgnoreCase(any(), anyString()))
            .thenReturn(Optional.empty())
            .thenReturn(Optional.of(mockCarTypeEntity));
        when(carPackageMapper.toCarType(any(CarTypeDTO.class))).thenReturn(mockCarTypeEntity);
        when(carTypeRepo.save(any(com.inohub.travel.carservice.entity.CarType.class)))
            .thenThrow(new DataIntegrityViolationException("Duplicate"));
        when(carPackageCarTypeRepo.save(any(CarPackageCarType.class))).thenReturn(mockCarPackageCarType);
        
        when(carPackageMapper.toCarPackageSeasonPrice(any(SeasonPriceDTO.class)))
            .thenReturn(new CarPackageSeasonPrice());
        when(carPackageSeasonPriceRepo.saveAll(anyList())).thenReturn(Arrays.asList(new CarPackageSeasonPrice()));

        // Act
        assertDoesNotThrow(() -> adminCarPackageService.addCarPackage(validRequest));

        // Assert
        verify(carTypeRepo).save(any(com.inohub.travel.carservice.entity.CarType.class));
        verify(carPackageCarTypeRepo).save(any(CarPackageCarType.class));
    }

    @Test
    void testAddCarPackage_ValidationFailure_DurationDaysMismatch() {
        // Arrange
        CreateCarPackageRequest invalidRequest = new CreateCarPackageRequest();
        invalidRequest.setDurationDays(3);
        invalidRequest.setItineraries(Arrays.asList(
            new ItineraryDTO(1, "Day 1", "Description", null),
            new ItineraryDTO(2, "Day 2", "Description", null)
        ));
        invalidRequest.setCarDetails(Arrays.asList(createValidCarTypeDTO()));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> adminCarPackageService.addCarPackage(invalidRequest)
        );
        assertEquals("Duration days must be equal to number of itineraries", exception.getMessage());
        
        verify(carPackageRepo, never()).save(any(CarPackage.class));
    }

    @Test
    void testAddCarPackage_ValidationFailure_SeasonPricesNotCoveringFullYear() {
        // Arrange
        CreateCarPackageRequest invalidRequest = new CreateCarPackageRequest();
        invalidRequest.setDurationDays(1);
        invalidRequest.setItineraries(Arrays.asList(
            new ItineraryDTO(1, "Day 1", "Description", null)
        ));
        
        // Season prices only cover months 3-8, not full year
        List<SeasonPriceDTO> incompleteSeasonPrices = Arrays.asList(
            new SeasonPriceDTO(3, 8, 5000.0)
        );
        
        CarTypeDTO carTypeDTO = createValidCarTypeDTO();
        carTypeDTO.setPrices(incompleteSeasonPrices);
        invalidRequest.setCarDetails(Arrays.asList(carTypeDTO));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> adminCarPackageService.addCarPackage(invalidRequest)
        );
        assertEquals("Season prices must cover from month 1 to month 12", exception.getMessage());
        
        verify(carPackageRepo, never()).save(any(CarPackage.class));
    }

    @Test
    void testAddCarPackage_ValidationFailure_EmptySeasonPrices() {
        // Arrange
        CreateCarPackageRequest invalidRequest = new CreateCarPackageRequest();
        invalidRequest.setDurationDays(1);
        invalidRequest.setItineraries(Arrays.asList(
            new ItineraryDTO(1, "Day 1", "Description", null)
        ));
        
        CarTypeDTO carTypeDTO = createValidCarTypeDTO();
        carTypeDTO.setPrices(Arrays.asList()); // Empty season prices
        invalidRequest.setCarDetails(Arrays.asList(carTypeDTO));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> adminCarPackageService.addCarPackage(invalidRequest)
        );
        assertEquals("No season prices provided", exception.getMessage());
        
        verify(carPackageRepo, never()).save(any(CarPackage.class));
    }

    @Test
    void testAddCarPackage_DataIntegrityViolationException() {
        // Arrange
        when(carPackageMapper.toCarPackage(any(CreateCarPackageRequest.class))).thenReturn(mockCarPackage);
        when(destinationRepo.findByNameIgnoreCaseAndStateIgnoreCase(anyString(), anyString()))
            .thenReturn(Optional.of(mockDestination));
        when(carPackageRepo.save(any(CarPackage.class))).thenReturn(mockCarPackage);
        
        when(carPackageMapper.toCarPackageItinerary(any(ItineraryDTO.class)))
            .thenReturn(new CarPackageItinerary());
        when(carPackageItineraryRepo.saveAll(anyList())).thenReturn(Arrays.asList(new CarPackageItinerary()));
        when(carPackageInclusionRepo.saveAll(anyList())).thenReturn(Arrays.asList(new CarPackageInclusion()));
        
        when(carTypeRepo.findByCarTypeAndCarNameIgnoreCase(any(), anyString()))
            .thenReturn(Optional.empty());
        when(carPackageMapper.toCarType(any(CarTypeDTO.class))).thenReturn(mockCarTypeEntity);
        when(carTypeRepo.save(any(com.inohub.travel.carservice.entity.CarType.class))).thenReturn(mockCarTypeEntity);
        when(carPackageCarTypeRepo.save(any(CarPackageCarType.class)))
            .thenThrow(new DataIntegrityViolationException("Duplicate car package car type"));

        // Act & Assert
        DuplicateCarPackageCarTypeException exception = assertThrows(
            DuplicateCarPackageCarTypeException.class,
            () -> adminCarPackageService.addCarPackage(validRequest)
        );
        assertEquals("Car Package with CarType already exists", exception.getMessage());
    }

    @Test
    void testAddCarPackage_GenericException() {
        // Arrange
        when(carPackageMapper.toCarPackage(any(CreateCarPackageRequest.class))).thenReturn(mockCarPackage);
        when(destinationRepo.findByNameIgnoreCaseAndStateIgnoreCase(anyString(), anyString()))
            .thenReturn(Optional.of(mockDestination));
        when(carPackageRepo.save(any(CarPackage.class))).thenThrow(new RuntimeException("Database connection failed"));

        // Act & Assert
        CarPackageCreationException exception = assertThrows(
            CarPackageCreationException.class,
            () -> adminCarPackageService.addCarPackage(validRequest)
        );
        assertEquals("Something went wrong while creating the car package", exception.getMessage());
    }

    @Test
    void testAddCarPackage_SeasonPricesCoveringFullYear() {
        // Arrange - Use the same structure as the working tests
        CreateCarPackageRequest validRequestWithFullYear = new CreateCarPackageRequest();
        validRequestWithFullYear.setTitle("Test Full Year Package");
        validRequestWithFullYear.setDescription("Test Description");
        validRequestWithFullYear.setDurationDays(1);
        validRequestWithFullYear.setThumbnailUrl("http://example.com/thumbnail.jpg");
        validRequestWithFullYear.setPickupLocation("Mumbai");
        validRequestWithFullYear.setDropLocation("Goa");
        
        // Set destination
        DestinationDTO destinationDTO = new DestinationDTO("Goa", "Maharashtra");
        validRequestWithFullYear.setDestination(destinationDTO);
        
        validRequestWithFullYear.setItineraries(Arrays.asList(
            new ItineraryDTO(1, "Day 1", "Description", null)
        ));
        
        // Set features
        validRequestWithFullYear.setIncludedFeatures(Arrays.asList("Fuel", "Driver"));
        validRequestWithFullYear.setExcludedFeatures(Arrays.asList("Food", "Accommodation"));
        
        // Season prices covering full year - months 1-6 and 7-12 (continuous coverage)
        List<SeasonPriceDTO> fullYearSeasonPrices = Arrays.asList(
            new SeasonPriceDTO(1, 6, 5000.0),
            new SeasonPriceDTO(7, 12, 6000.0)
        );
        
        // Create car type DTO directly instead of using helper method to avoid conflicts
        CarTypeDTO carTypeDTO = new CarTypeDTO();
        carTypeDTO.setCarType(CarType.SUV);
        carTypeDTO.setCarName("Innova Crysta");
        carTypeDTO.setCapacity(7);
        carTypeDTO.setLuggageCapacity(3);
        carTypeDTO.setAcAvailable(true);
        carTypeDTO.setNotes("Comfortable SUV");
        carTypeDTO.setPrices(fullYearSeasonPrices);
        validRequestWithFullYear.setCarDetails(Arrays.asList(carTypeDTO));

        // Use the same mock setup as the working tests
        when(carPackageMapper.toCarPackage(any(CreateCarPackageRequest.class))).thenReturn(mockCarPackage);
        when(destinationRepo.findByNameIgnoreCaseAndStateIgnoreCase(anyString(), anyString()))
            .thenReturn(Optional.of(mockDestination));
        when(carPackageRepo.save(any(CarPackage.class))).thenReturn(mockCarPackage);
        
        when(carPackageMapper.toCarPackageItinerary(any(ItineraryDTO.class)))
            .thenReturn(new CarPackageItinerary());
        when(carPackageItineraryRepo.saveAll(anyList())).thenReturn(Arrays.asList(new CarPackageItinerary()));
        when(carPackageInclusionRepo.saveAll(anyList())).thenReturn(Arrays.asList(new CarPackageInclusion()));
        
        when(carTypeRepo.findByCarTypeAndCarNameIgnoreCase(any(), anyString()))
            .thenReturn(Optional.empty());
        when(carPackageMapper.toCarType(any(CarTypeDTO.class))).thenReturn(mockCarTypeEntity);
        when(carTypeRepo.save(any(com.inohub.travel.carservice.entity.CarType.class))).thenReturn(mockCarTypeEntity);
        when(carPackageCarTypeRepo.save(any(CarPackageCarType.class))).thenReturn(mockCarPackageCarType);
        
        when(carPackageMapper.toCarPackageSeasonPrice(any(SeasonPriceDTO.class)))
            .thenReturn(new CarPackageSeasonPrice());
        when(carPackageSeasonPriceRepo.saveAll(anyList())).thenReturn(Arrays.asList(new CarPackageSeasonPrice()));

        // Act
        assertDoesNotThrow(() -> adminCarPackageService.addCarPackage(validRequestWithFullYear));

        // Assert - Use the same verification as the working tests
        verify(carPackageRepo).save(any(CarPackage.class));
        verify(carPackageItineraryRepo).saveAll(anyList());
        verify(carPackageInclusionRepo).saveAll(anyList());
        verify(carTypeRepo).save(any(com.inohub.travel.carservice.entity.CarType.class));
        verify(carPackageCarTypeRepo).save(any(CarPackageCarType.class));
        verify(carPackageSeasonPriceRepo).saveAll(anyList());
    }

    private CarTypeDTO createValidCarTypeDTO() {
        CarTypeDTO carTypeDTO = new CarTypeDTO();
        carTypeDTO.setCarType(CarType.SUV);
        carTypeDTO.setCarName("Innova Crysta");
        carTypeDTO.setCapacity(7);
        carTypeDTO.setLuggageCapacity(3);
        carTypeDTO.setAcAvailable(true);
        carTypeDTO.setNotes("Comfortable SUV");
        carTypeDTO.setPrices(Arrays.asList(
            new SeasonPriceDTO(1, 12, 5000.0)
        ));
        return carTypeDTO;
    }
}
