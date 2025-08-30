package com.inohub.travel.carservice.service;

import com.inohub.travel.carservice.dto.CarTypeDTO;
import com.inohub.travel.carservice.dto.CreateCarPackageRequest;
import com.inohub.travel.carservice.dto.DestinationDTO;
import com.inohub.travel.carservice.dto.SeasonPriceDTO;
import com.inohub.travel.carservice.entity.*;
import com.inohub.travel.carservice.enums.InclusionType;
import com.inohub.travel.carservice.mapper.CarPackageMapper;
import com.inohub.travel.carservice.repo.*;
import com.inohub.travel.common.entity.Destination;
import com.inohub.travel.common.exception.CarPackageCreationException;
import com.inohub.travel.common.exception.DuplicateCarPackageCarTypeException;
import com.inohub.travel.common.repo.DestinationRepo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Stream;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminCarPackageService {

    private final CarPackageRepo carPackageRepo;
    private final CarPackageItineraryRepo carPackageItineraryRepo;
    private final CarPackageInclusionRepo carPackageInclusionRepo;
    private final CarTypeRepo carTypeRepo;
    private final CarPackageCarTypeRepo carPackageCarTypeRepo;
    private final CarPackageSeasonPriceRepo carPackageSeasonPriceRepo;
    private final DestinationRepo destinationRepo;
    private final CarPackageMapper carPackageMapper;

    @Transactional
    public void addCarPackage(CreateCarPackageRequest createCarPackageRequest) {
        try {
            validateCarPackage(createCarPackageRequest);
            CarPackage carPackage = carPackageMapper.toCarPackage(createCarPackageRequest);
            //check the name and state combination is present or not if not map and save
            DestinationDTO destinationDTO = createCarPackageRequest.getDestination();
            Destination destination = destinationRepo.findByNameIgnoreCaseAndStateIgnoreCase(destinationDTO.getName(), destinationDTO.getState())
                    .orElseGet(() -> {
                        try {
                            return destinationRepo.save(carPackageMapper.toDestinationDTO(destinationDTO));
                        } catch (DataIntegrityViolationException e) {
                            return destinationRepo.findByNameIgnoreCaseAndStateIgnoreCase(destinationDTO.getName(), destinationDTO.getState()).orElseThrow();
                        }
                    });
            carPackage.setDestination(destination);
            carPackageRepo.save(carPackage);

            //set the itinerary list
            List<CarPackageItinerary> carPackageItineraries = createCarPackageRequest.getItineraries().stream().map(itineraryDTO -> {
                CarPackageItinerary carPackageItinerary = carPackageMapper.toCarPackageItinerary(itineraryDTO);
                carPackageItinerary.setCarPackage(carPackage);
                return carPackageItinerary;
            }).toList();
            carPackageItineraryRepo.saveAll(carPackageItineraries);

            //create List of all features(included, excluded)
            List<CarPackageInclusion> carPackageInclusions = createCarPackageRequest.getIncludedFeatures().stream().map(desc -> {
                CarPackageInclusion carPackageInclusion = new CarPackageInclusion();
                carPackageInclusion.setType(InclusionType.INCLUDED);
                carPackageInclusion.setDescription(desc);
                carPackageInclusion.setCarPackage(carPackage);
                return carPackageInclusion;
            }).toList();
            List<CarPackageInclusion> carPackageExclusions = createCarPackageRequest.getExcludedFeatures().stream().map(desc -> {
                CarPackageInclusion carPackageInclusion = new CarPackageInclusion();
                carPackageInclusion.setType(InclusionType.EXCLUDED);
                carPackageInclusion.setDescription(desc);
                carPackageInclusion.setCarPackage(carPackage);
                return carPackageInclusion;
            }).toList();
            List<CarPackageInclusion> carPackageFeatureList = Stream.concat(carPackageInclusions.stream(), carPackageExclusions.stream()).toList();
            carPackageInclusionRepo.saveAll(carPackageFeatureList);

            //Set CarType
            createCarPackageRequest.getCarDetails().forEach(carTypeDTO -> {
                CarType carType = carTypeRepo.findByCarTypeAndCarNameIgnoreCase(carTypeDTO.getCarType(), carTypeDTO.getCarName()).orElseGet(
                        () -> {
                            try {
                                return carTypeRepo.save(carPackageMapper.toCarType(carTypeDTO));
                            } catch (DataIntegrityViolationException e) {
                                return carTypeRepo.findByCarTypeAndCarNameIgnoreCase(carTypeDTO.getCarType(), carTypeDTO.getCarName()).orElseThrow();
                            }
                        });
                CarPackageCarType carPackageCarType = new CarPackageCarType();
                carPackageCarType.setCarPackage(carPackage);
                carPackageCarType.setCarType(carType);
                carPackageCarTypeRepo.save(carPackageCarType);
                List<CarPackageSeasonPrice> carPackageSeasonPrices = carTypeDTO.getPrices().stream().map(carPackageMapper::toCarPackageSeasonPrice).map(carPackageSeasonPrice -> {
                    carPackageSeasonPrice.setCarPackageCarType(carPackageCarType);
                    return carPackageSeasonPrice;
                }).toList();
                carPackageSeasonPriceRepo.saveAll(carPackageSeasonPrices);
            });
        } catch (IllegalArgumentException e) {
            log.error("Package Creation validation failed: {}", e.getMessage());
            throw e;
        } catch (DataIntegrityViolationException e) {
            throw new DuplicateCarPackageCarTypeException("Car Package with CarType already exists");
        } catch (Exception e) {
            throw new CarPackageCreationException("Something went wrong while creating the car package");
        }
    }

    private void validateCarPackage(CreateCarPackageRequest createCarPackageRequest) {
        if (createCarPackageRequest.getDurationDays() != createCarPackageRequest.getItineraries().size())
            throw new IllegalArgumentException("Duration days must be equal to number of itineraries");
        for (CarTypeDTO carTypeDTO : createCarPackageRequest.getCarDetails()) {
            List<SeasonPriceDTO> seasonPriceDTOS = carTypeDTO.getPrices();
            int startMonth = seasonPriceDTOS.stream().mapToInt(SeasonPriceDTO::getStartMonth).min().orElseThrow(() -> new IllegalArgumentException("No season prices provided"));
            int endMonth = seasonPriceDTOS.stream().mapToInt(SeasonPriceDTO::getEndMonth).max().orElseThrow(() -> new IllegalArgumentException("No season prices provided"));
            if (startMonth != 1 || endMonth != 12) {
                throw new IllegalArgumentException("Season prices must cover from month 1 to month 12");
            }
        }
    }


    public void changeCarPackageStatus(long id, boolean status) {
        CarPackage carPackage = carPackageRepo.findById(id).orElseThrow(()-> new IllegalArgumentException("Car package not found"));
        carPackage.setIsActive(status);
        carPackageRepo.save(carPackage);
    }
}
