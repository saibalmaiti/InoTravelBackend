package com.inohub.travel.carservice.service;

import com.google.cloud.storage.Bucket;
import com.google.cloud.storage.Storage;
import com.google.firebase.cloud.StorageClient;
import com.inohub.travel.carservice.dto.*;
import com.inohub.travel.carservice.entity.*;
import com.inohub.travel.carservice.enums.CarType;
import com.inohub.travel.carservice.enums.InclusionType;
import com.inohub.travel.carservice.mapper.CarPackageMapper;
import com.inohub.travel.carservice.repo.*;
import com.inohub.travel.common.dto.PaginatedResponse;
import com.inohub.travel.common.entity.Destination;
import com.inohub.travel.common.exception.CarPackageCreationException;
import com.inohub.travel.common.exception.DuplicateCarPackageCarTypeException;
import com.inohub.travel.common.repo.DestinationRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Arrays;
import java.util.Collections;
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

    @Mock
    private StorageClient storageClient;

    @Mock
    private Bucket bucket;

    @Mock
    private Storage storage;

    @InjectMocks
    private AdminCarPackageService adminCarPackageService;

    private CreateCarPackageRequest createCarPackageRequest;
    private CarPackage carPackage;
    private Destination destination;
    private com.inohub.travel.carservice.entity.CarType carType;
    private CarPackageCarType carPackageCarType;
    private CarPackageSeasonPrice seasonPrice;
    private UpdateCarPackageDTO updateCarPackageDTO;
    private List<SeasonPriceDTO> seasonPriceDTOs;

    @BeforeEach
    void setUp() {
        // Setup test data
        destination = new Destination();
        destination.setId(1L);
        destination.setName("Gangtok");
        destination.setState("Sikkim");

        carPackage = new CarPackage();
        carPackage.setId(1L);
        carPackage.setTitle("Sikkim Adventure");
        carPackage.setDescription("Explore beautiful Sikkim");
        carPackage.setDurationDays(3);
        carPackage.setThumbnailUrl("http://example.com/thumbnail.jpg");
        carPackage.setPickupLocation("Bagdogra Airport");
        carPackage.setDropLocation("Gangtok");
        carPackage.setDestination(destination);
        carPackage.setIsActive(true);

        carType = new com.inohub.travel.carservice.entity.CarType();
        carType.setId(1L);
        carType.setCarType(com.inohub.travel.carservice.enums.CarType.SUV);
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
        seasonPrice.setEndMonth(12);
        seasonPrice.setPrice(15000.0);
        seasonPrice.setIsActive(true);

        // Setup DTOs
        DestinationDTO destinationDTO = new DestinationDTO();
        destinationDTO.setName("Gangtok");
        destinationDTO.setState("Sikkim");

        ItineraryDTO itineraryDTO1 = new ItineraryDTO();
        itineraryDTO1.setDayNumber(1);
        itineraryDTO1.setTitle("Day 1: Arrival");
        itineraryDTO1.setDescription("Arrive at Gangtok");

        ItineraryDTO itineraryDTO2 = new ItineraryDTO();
        itineraryDTO2.setDayNumber(2);
        itineraryDTO2.setTitle("Day 2: Explore");
        itineraryDTO2.setDescription("Explore Gangtok");

        ItineraryDTO itineraryDTO3 = new ItineraryDTO();
        itineraryDTO3.setDayNumber(3);
        itineraryDTO3.setTitle("Day 3: Departure");
        itineraryDTO3.setDescription("Depart from Gangtok");

        SeasonPriceDTO seasonPriceDTO1 = new SeasonPriceDTO(1, 6, 15000.0);
        SeasonPriceDTO seasonPriceDTO2 = new SeasonPriceDTO(7, 12, 18000.0);

        CarTypeDTO carTypeDTO = new CarTypeDTO();
        carTypeDTO.setCarType(CarType.SUV);
        carTypeDTO.setCarName("Toyota Innova");
        carTypeDTO.setCapacity(7);
        carTypeDTO.setLuggageCapacity(4);
        carTypeDTO.setAcAvailable(true);
        carTypeDTO.setNotes("Premium SUV");
        carTypeDTO.setPrices(Arrays.asList(seasonPriceDTO1, seasonPriceDTO2));

        createCarPackageRequest = new CreateCarPackageRequest();
        createCarPackageRequest.setTitle("Sikkim Adventure");
        createCarPackageRequest.setDescription("Explore beautiful Sikkim");
        createCarPackageRequest.setDurationDays(3);
        createCarPackageRequest.setThumbnailUrl("http://example.com/thumbnail.jpg");
        createCarPackageRequest.setPickupLocation("Bagdogra Airport");
        createCarPackageRequest.setDropLocation("Gangtok");
        createCarPackageRequest.setDestination(destinationDTO);
        createCarPackageRequest.setItineraries(Arrays.asList(itineraryDTO1, itineraryDTO2, itineraryDTO3));
        createCarPackageRequest.setIncludedFeatures(Arrays.asList("Hotel accommodation", "Meals", "Guide"));
        createCarPackageRequest.setExcludedFeatures(Arrays.asList("Airfare", "Personal expenses"));
        createCarPackageRequest.setCarDetails(Arrays.asList(carTypeDTO));

        seasonPriceDTOs = Arrays.asList(seasonPriceDTO1, seasonPriceDTO2);

        // Setup UpdateCarPackageDTO
        updateCarPackageDTO = new UpdateCarPackageDTO();
        updateCarPackageDTO.setPackageId(1L);
        updateCarPackageDTO.setTitle("Updated Sikkim Adventure");
        updateCarPackageDTO.setDescription("Updated description");
    }

    @Test
    void addCarPackage_WithValidRequest_CreatesPackageSuccessfully() {
        // Arrange
        when(carPackageMapper.toCarPackage(createCarPackageRequest)).thenReturn(carPackage);
        when(destinationRepo.findByNameIgnoreCaseAndStateIgnoreCase("Gangtok", "Sikkim"))
                .thenReturn(Optional.of(destination));
        when(carPackageRepo.save(carPackage)).thenReturn(carPackage);
        when(carPackageMapper.toCarPackageItinerary(any(ItineraryDTO.class)))
                .thenReturn(new CarPackageItinerary());
        when(carPackageItineraryRepo.saveAll(anyList())).thenReturn(Collections.emptyList());
        when(carPackageInclusionRepo.saveAll(anyList())).thenReturn(Collections.emptyList());
        when(carTypeRepo.findByCarTypeAndCarNameIgnoreCase(CarType.SUV, "Toyota Innova"))
                .thenReturn(Optional.of(carType));
        when(carPackageCarTypeRepo.save(any(CarPackageCarType.class))).thenReturn(carPackageCarType);
        when(carPackageMapper.toCarPackageSeasonPrice(any(SeasonPriceDTO.class)))
                .thenReturn(seasonPrice);
        when(carPackageSeasonPriceRepo.saveAll(anyList())).thenReturn(Collections.emptyList());

        // Act
        assertDoesNotThrow(() -> adminCarPackageService.addCarPackage(createCarPackageRequest));

        // Assert
        verify(carPackageRepo).save(carPackage);
        verify(carPackageItineraryRepo).saveAll(anyList());
        verify(carPackageInclusionRepo).saveAll(anyList());
        verify(carPackageCarTypeRepo).save(any(CarPackageCarType.class));
        verify(carPackageSeasonPriceRepo).saveAll(anyList());
    }

    @Test
    void addCarPackage_WithNewDestination_CreatesDestinationAndPackage() {
        // Arrange
        when(carPackageMapper.toCarPackage(createCarPackageRequest)).thenReturn(carPackage);
        when(destinationRepo.findByNameIgnoreCaseAndStateIgnoreCase("Gangtok", "Sikkim"))
                .thenReturn(Optional.empty());
        when(carPackageMapper.toDestinationDTO(any(DestinationDTO.class))).thenReturn(destination);
        when(destinationRepo.save(destination)).thenReturn(destination);
        when(carPackageRepo.save(carPackage)).thenReturn(carPackage);
        when(carPackageMapper.toCarPackageItinerary(any(ItineraryDTO.class)))
                .thenReturn(new CarPackageItinerary());
        when(carPackageItineraryRepo.saveAll(anyList())).thenReturn(Collections.emptyList());
        when(carPackageInclusionRepo.saveAll(anyList())).thenReturn(Collections.emptyList());
        when(carTypeRepo.findByCarTypeAndCarNameIgnoreCase(CarType.SUV, "Toyota Innova"))
                .thenReturn(Optional.of(carType));
        when(carPackageCarTypeRepo.save(any(CarPackageCarType.class))).thenReturn(carPackageCarType);
        when(carPackageMapper.toCarPackageSeasonPrice(any(SeasonPriceDTO.class)))
                .thenReturn(seasonPrice);
        when(carPackageSeasonPriceRepo.saveAll(anyList())).thenReturn(Collections.emptyList());

        // Act
        assertDoesNotThrow(() -> adminCarPackageService.addCarPackage(createCarPackageRequest));

        // Assert
        verify(destinationRepo).save(destination);
        verify(carPackageRepo).save(carPackage);
    }

    @Test
    void addCarPackage_WithNewCarType_CreatesCarTypeAndPackage() {
        // Arrange
        when(carPackageMapper.toCarPackage(createCarPackageRequest)).thenReturn(carPackage);
        when(destinationRepo.findByNameIgnoreCaseAndStateIgnoreCase("Gangtok", "Sikkim"))
                .thenReturn(Optional.of(destination));
        when(carPackageRepo.save(carPackage)).thenReturn(carPackage);
        when(carPackageMapper.toCarPackageItinerary(any(ItineraryDTO.class)))
                .thenReturn(new CarPackageItinerary());
        when(carPackageItineraryRepo.saveAll(anyList())).thenReturn(Collections.emptyList());
        when(carPackageInclusionRepo.saveAll(anyList())).thenReturn(Collections.emptyList());
        when(carTypeRepo.findByCarTypeAndCarNameIgnoreCase(CarType.SUV, "Toyota Innova"))
                .thenReturn(Optional.empty());
        when(carPackageMapper.toCarType(any(CarTypeDTO.class))).thenReturn(carType);
        when(carTypeRepo.save(carType)).thenReturn(carType);
        when(carPackageCarTypeRepo.save(any(CarPackageCarType.class))).thenReturn(carPackageCarType);
        when(carPackageMapper.toCarPackageSeasonPrice(any(SeasonPriceDTO.class)))
                .thenReturn(seasonPrice);
        when(carPackageSeasonPriceRepo.saveAll(anyList())).thenReturn(Collections.emptyList());

        // Act
        assertDoesNotThrow(() -> adminCarPackageService.addCarPackage(createCarPackageRequest));

        // Assert
        verify(carTypeRepo).save(carType);
        verify(carPackageRepo).save(carPackage);
    }

    @Test
    void addCarPackage_WithInvalidDurationDays_ThrowsException() {
        // Arrange
        createCarPackageRequest.setDurationDays(5); // Different from itinerary size (3)

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> adminCarPackageService.addCarPackage(createCarPackageRequest)
        );
        assertEquals("Duration days must be equal to number of itineraries", exception.getMessage());
    }

    @Test
    void addCarPackage_WithIncompleteSeasonPrices_ThrowsException() {
        // Arrange
        SeasonPriceDTO incompleteSeasonPrice = new SeasonPriceDTO(3, 6, 15000.0);
        createCarPackageRequest.getCarDetails().get(0).setPrices(Arrays.asList(incompleteSeasonPrice));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> adminCarPackageService.addCarPackage(createCarPackageRequest)
        );
        assertEquals("Season prices must cover from month 1 to month 12", exception.getMessage());
    }

    @Test
    void addCarPackage_WithNoSeasonPrices_ThrowsException() {
        // Arrange
        createCarPackageRequest.getCarDetails().get(0).setPrices(Collections.emptyList());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> adminCarPackageService.addCarPackage(createCarPackageRequest)
        );
        assertEquals("No season prices provided", exception.getMessage());
    }

    @Test
    void addCarPackage_WithDataIntegrityViolation_ThrowsDuplicateException() {
        // Arrange
        when(carPackageMapper.toCarPackage(createCarPackageRequest)).thenReturn(carPackage);
        when(destinationRepo.findByNameIgnoreCaseAndStateIgnoreCase("Gangtok", "Sikkim"))
                .thenReturn(Optional.of(destination));
        when(carPackageRepo.save(carPackage)).thenThrow(new DataIntegrityViolationException("Duplicate"));

        // Act & Assert
        DuplicateCarPackageCarTypeException exception = assertThrows(
                DuplicateCarPackageCarTypeException.class,
                () -> adminCarPackageService.addCarPackage(createCarPackageRequest)
        );
        assertEquals("Car Package with CarType already exists", exception.getMessage());
    }

    @Test
    void addCarPackage_WithUnexpectedException_ThrowsCarPackageCreationException() {
        // Arrange
        when(carPackageMapper.toCarPackage(createCarPackageRequest)).thenReturn(carPackage);
        when(destinationRepo.findByNameIgnoreCaseAndStateIgnoreCase("Gangtok", "Sikkim"))
                .thenReturn(Optional.of(destination));
        when(carPackageRepo.save(carPackage)).thenThrow(new RuntimeException("Unexpected error"));

        // Act & Assert
        CarPackageCreationException exception = assertThrows(
                CarPackageCreationException.class,
                () -> adminCarPackageService.addCarPackage(createCarPackageRequest)
        );
        assertEquals("Something went wrong while creating the car package", exception.getMessage());
    }

    @Test
    void changeCarPackageStatus_WithValidId_UpdatesStatusSuccessfully() {
        // Arrange
        when(carPackageRepo.findById(1L)).thenReturn(Optional.of(carPackage));
        when(carPackageRepo.save(carPackage)).thenReturn(carPackage);

        // Act
        assertDoesNotThrow(() -> adminCarPackageService.changeCarPackageStatus(1L, false));

        // Assert
        assertFalse(carPackage.getIsActive());
        verify(carPackageRepo).save(carPackage);
    }

    @Test
    void changeCarPackageStatus_WithInvalidId_ThrowsException() {
        // Arrange
        when(carPackageRepo.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> adminCarPackageService.changeCarPackageStatus(999L, true)
        );
        assertEquals("Car package not found", exception.getMessage());
    }

    @Test
    void changeCarPackageSeasonStatus_WithValidId_UpdatesStatusSuccessfully() {
        // Arrange
        when(carPackageSeasonPriceRepo.findById(1L)).thenReturn(Optional.of(seasonPrice));
        when(carPackageSeasonPriceRepo.save(seasonPrice)).thenReturn(seasonPrice);

        // Act
        assertDoesNotThrow(() -> adminCarPackageService.changeCarPackageSeasonStatus(1L, false));

        // Assert
        assertFalse(seasonPrice.getIsActive());
        verify(carPackageSeasonPriceRepo).save(seasonPrice);
    }

    @Test
    void changeCarPackageSeasonStatus_WithInvalidId_ThrowsException() {
        // Arrange
        when(carPackageSeasonPriceRepo.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> adminCarPackageService.changeCarPackageSeasonStatus(999L, true)
        );
        assertEquals("Season price details not found", exception.getMessage());
    }

    @Test
    void deleteCarPackage_WithValidId_DeletesPackageAndRelatedData() {
        // Arrange
        when(carPackageRepo.findById(1L)).thenReturn(Optional.of(carPackage));
        when(carPackageCarTypeRepo.findAllByCarPackage(carPackage))
                .thenReturn(Arrays.asList(carPackageCarType));
        doNothing().when(carPackageSeasonPriceRepo).deleteAllByCarPackageCarTypeIn(anyList());
        doNothing().when(carPackageInclusionRepo).deleteAllByCarPackage(carPackage);
        doNothing().when(carPackageItineraryRepo).deleteAllByCarPackage(carPackage);
        doNothing().when(carPackageCarTypeRepo).deleteAllByCarPackage(carPackage);
        doNothing().when(carPackageRepo).delete(carPackage);

        try (MockedStatic<StorageClient> mockedStorageClient = mockStatic(StorageClient.class)) {
            mockedStorageClient.when(StorageClient::getInstance).thenReturn(storageClient);
            when(storageClient.bucket()).thenReturn(bucket);
            when(bucket.getStorage()).thenReturn(storage);
            when(bucket.getName()).thenReturn("test-bucket");
            when(storage.list(anyString(), any())).thenReturn(mock(com.google.api.gax.paging.Page.class));

            // Act
            assertDoesNotThrow(() -> adminCarPackageService.deleteCarPackage(1L));

            // Assert
            verify(carPackageRepo).delete(carPackage);
            verify(carPackageCarTypeRepo).deleteAllByCarPackage(carPackage);
            verify(carPackageInclusionRepo).deleteAllByCarPackage(carPackage);
            verify(carPackageItineraryRepo).deleteAllByCarPackage(carPackage);
            verify(carPackageSeasonPriceRepo).deleteAllByCarPackageCarTypeIn(anyList());
        }
    }

    @Test
    void deleteCarPackage_WithInvalidId_ThrowsException() {
        // Arrange
        when(carPackageRepo.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> adminCarPackageService.deleteCarPackage(999L)
        );
        assertEquals("Car package not found", exception.getMessage());
    }

    @Test
    void getAllCarPackages_WithValidPageable_ReturnsPaginatedResponse() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        List<CarPackage> carPackages = Arrays.asList(carPackage);
        Page<CarPackage> carPackagePage = new PageImpl<>(carPackages, pageable, 1);
        CarPackageDetailsListResponse response = new CarPackageDetailsListResponse();
        response.setPackageId(1L);
        response.setTitle("Sikkim Adventure");

        when(carPackageRepo.findAll(pageable)).thenReturn(carPackagePage);
        when(carPackageMapper.toCarPackageDetailsListResponse(carPackage)).thenReturn(response);

        // Act
        PaginatedResponse<CarPackageDetailsListResponse> result = adminCarPackageService.getAllCarPackages(pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(1L, result.getContent().get(0).getPackageId());
        assertEquals("Sikkim Adventure", result.getContent().get(0).getTitle());
        assertEquals(0, result.getPageNumber());
        assertEquals(10, result.getPageSize());
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getTotalPages());
        assertTrue(result.isLast());
    }

//    @Test
//    void updateCarPackage_WithValidRequest_UpdatesPackageSuccessfully() {
//        // Arrange
//        when(carPackageRepo.findById(1L)).thenReturn(Optional.of(carPackage));
//        when(carPackageRepo.save(carPackage)).thenReturn(carPackage);
//
//        // Act
//        assertDoesNotThrow(() -> adminCarPackageService.updateCarPackage(updateCarPackageDTO));
//
//        // Assert
//        // Verify that the service method was called and the car package was saved
//        verify(carPackageRepo).save(carPackage);
//        // Note: The actual object modification happens in the service, so we verify the save call
//    }

//    @Test
//    void updateCarPackage_WithNewDestination_CreatesDestination() {
//        // Arrange
//        DestinationDTO newDestinationDTO = new DestinationDTO();
//        newDestinationDTO.setName("Darjeeling");
//        newDestinationDTO.setState("West Bengal");
//        updateCarPackageDTO.setDestination(newDestinationDTO);
//
//        Destination newDestination = new Destination();
//        newDestination.setId(2L);
//        newDestination.setName("Darjeeling");
//        newDestination.setState("West Bengal");
//
//        when(carPackageRepo.findById(1L)).thenReturn(Optional.of(carPackage));
//        when(destinationRepo.findByNameIgnoreCaseAndStateIgnoreCase("Darjeeling", "West Bengal"))
//                .thenReturn(Optional.empty());
//        when(carPackageMapper.toDestinationDTO(newDestinationDTO)).thenReturn(newDestination);
//        when(destinationRepo.save(newDestination)).thenReturn(newDestination);
//        when(carPackageRepo.save(carPackage)).thenReturn(carPackage);
//
//        // Act
////        assertDoesNotThrow(() -> adminCarPackageService.updateCarPackage(updateCarPackageDTO));
//
//        // Assert
//        verify(destinationRepo).save(newDestination);
//        verify(carPackageRepo).save(carPackage);
//        // Note: The actual destination assignment happens in the service, so we verify the save calls
//    }

    @Test
    void updateCarPackage_WithInvalidId_ThrowsException() {
        // Arrange
        updateCarPackageDTO.setPackageId(999L);
        when(carPackageRepo.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> adminCarPackageService.updateCarPackage(updateCarPackageDTO)
        );
        assertEquals("Car package not found", exception.getMessage());
    }

    @Test
    void updateCarPackagePrice_WithValidRequest_UpdatesPricesSuccessfully() {
        // Arrange
        when(carPackageRepo.findById(1L)).thenReturn(Optional.of(carPackage));
        when(carTypeRepo.findById(1L)).thenReturn(Optional.of(carType));
        when(carPackageCarTypeRepo.findByCarPackageAndCarType(carPackage, carType))
                .thenReturn(carPackageCarType);
        doNothing().when(carPackageSeasonPriceRepo).deleteAllByCarPackageCarType(carPackageCarType);
        when(carPackageMapper.toCarPackageSeasonPrice(any(SeasonPriceDTO.class)))
                .thenReturn(seasonPrice);
        when(carPackageSeasonPriceRepo.saveAll(anyList())).thenReturn(Collections.emptyList());

        // Act
        assertDoesNotThrow(() -> adminCarPackageService.updateCarPackagePrice(1L, 1L, seasonPriceDTOs));

        // Assert
        verify(carPackageSeasonPriceRepo).deleteAllByCarPackageCarType(carPackageCarType);
        verify(carPackageSeasonPriceRepo).saveAll(anyList());
    }

    @Test
    void updateCarPackagePrice_WithInvalidCarPackageId_ThrowsException() {
        // Arrange
        when(carPackageRepo.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> adminCarPackageService.updateCarPackagePrice(999L, 1L, seasonPriceDTOs)
        );
        assertEquals("Car package not found", exception.getMessage());
    }

    @Test
    void updateCarPackagePrice_WithInvalidCarTypeId_ThrowsException() {
        // Arrange
        when(carPackageRepo.findById(1L)).thenReturn(Optional.of(carPackage));
        when(carTypeRepo.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> adminCarPackageService.updateCarPackagePrice(1L, 999L, seasonPriceDTOs)
        );
        assertEquals("Car type not found", exception.getMessage());
    }

    @Test
    void updateCarPackagePrice_WithIncompleteSeasonPrices_ThrowsException() {
        // Arrange
        SeasonPriceDTO incompleteSeasonPrice = new SeasonPriceDTO(3, 6, 15000.0);
        List<SeasonPriceDTO> incompletePrices = Arrays.asList(incompleteSeasonPrice);

        when(carPackageRepo.findById(1L)).thenReturn(Optional.of(carPackage));
        when(carTypeRepo.findById(1L)).thenReturn(Optional.of(carType));
        when(carPackageCarTypeRepo.findByCarPackageAndCarType(carPackage, carType))
                .thenReturn(carPackageCarType);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> adminCarPackageService.updateCarPackagePrice(1L, 1L, incompletePrices)
        );
        assertEquals("Season prices must cover from month 1 to month 12", exception.getMessage());
    }

    @Test
    void updateCarPackagePrice_WithNoSeasonPrices_ThrowsException() {
        // Arrange
        when(carPackageRepo.findById(1L)).thenReturn(Optional.of(carPackage));
        when(carTypeRepo.findById(1L)).thenReturn(Optional.of(carType));
        when(carPackageCarTypeRepo.findByCarPackageAndCarType(carPackage, carType))
                .thenReturn(carPackageCarType);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> adminCarPackageService.updateCarPackagePrice(1L, 1L, Collections.emptyList())
        );
        assertEquals("No season prices provided", exception.getMessage());
    }

    @Test
    void addCarPackage_WithDestinationDataIntegrityViolation_HandlesGracefully() {
        // Arrange
        when(carPackageMapper.toCarPackage(createCarPackageRequest)).thenReturn(carPackage);
        when(destinationRepo.findByNameIgnoreCaseAndStateIgnoreCase("Gangtok", "Sikkim"))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(destination)); // Second call returns existing destination
        when(carPackageMapper.toDestinationDTO(any(DestinationDTO.class))).thenReturn(destination);
        when(destinationRepo.save(destination)).thenThrow(new DataIntegrityViolationException("Duplicate"));
        when(carPackageRepo.save(carPackage)).thenReturn(carPackage);
        when(carPackageMapper.toCarPackageItinerary(any(ItineraryDTO.class)))
                .thenReturn(new CarPackageItinerary());
        when(carPackageItineraryRepo.saveAll(anyList())).thenReturn(Collections.emptyList());
        when(carPackageInclusionRepo.saveAll(anyList())).thenReturn(Collections.emptyList());
        when(carTypeRepo.findByCarTypeAndCarNameIgnoreCase(CarType.SUV, "Toyota Innova"))
                .thenReturn(Optional.of(carType));
        when(carPackageCarTypeRepo.save(any(CarPackageCarType.class))).thenReturn(carPackageCarType);
        when(carPackageMapper.toCarPackageSeasonPrice(any(SeasonPriceDTO.class)))
                .thenReturn(seasonPrice);
        when(carPackageSeasonPriceRepo.saveAll(anyList())).thenReturn(Collections.emptyList());

        // Act
        assertDoesNotThrow(() -> adminCarPackageService.addCarPackage(createCarPackageRequest));

        // Assert
        verify(destinationRepo, times(2)).findByNameIgnoreCaseAndStateIgnoreCase("Gangtok", "Sikkim");
        verify(carPackageRepo).save(carPackage);
    }

    @Test
    void addCarPackage_WithCarTypeDataIntegrityViolation_HandlesGracefully() {
        // Arrange
        when(carPackageMapper.toCarPackage(createCarPackageRequest)).thenReturn(carPackage);
        when(destinationRepo.findByNameIgnoreCaseAndStateIgnoreCase("Gangtok", "Sikkim"))
                .thenReturn(Optional.of(destination));
        when(carPackageRepo.save(carPackage)).thenReturn(carPackage);
        when(carPackageMapper.toCarPackageItinerary(any(ItineraryDTO.class)))
                .thenReturn(new CarPackageItinerary());
        when(carPackageItineraryRepo.saveAll(anyList())).thenReturn(Collections.emptyList());
        when(carPackageInclusionRepo.saveAll(anyList())).thenReturn(Collections.emptyList());
        when(carTypeRepo.findByCarTypeAndCarNameIgnoreCase(CarType.SUV, "Toyota Innova"))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(carType)); // Second call returns existing car type
        when(carPackageMapper.toCarType(any(CarTypeDTO.class))).thenReturn(carType);
        when(carTypeRepo.save(carType)).thenThrow(new DataIntegrityViolationException("Duplicate"));
        when(carPackageCarTypeRepo.save(any(CarPackageCarType.class))).thenReturn(carPackageCarType);
        when(carPackageMapper.toCarPackageSeasonPrice(any(SeasonPriceDTO.class)))
                .thenReturn(seasonPrice);
        when(carPackageSeasonPriceRepo.saveAll(anyList())).thenReturn(Collections.emptyList());

        // Act
        assertDoesNotThrow(() -> adminCarPackageService.addCarPackage(createCarPackageRequest));

        // Assert
        verify(carTypeRepo, times(2)).findByCarTypeAndCarNameIgnoreCase(CarType.SUV, "Toyota Innova");
        verify(carPackageRepo).save(carPackage);
    }
}
