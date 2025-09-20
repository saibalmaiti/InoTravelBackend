package com.inohub.travel.carservice.service;

import com.google.api.gax.paging.Page;
import com.google.cloud.storage.*;
import com.google.cloud.storage.Bucket;
import com.google.firebase.cloud.StorageClient;
import com.inohub.travel.carservice.dto.*;
import com.inohub.travel.carservice.entity.*;
import com.inohub.travel.carservice.enums.InclusionType;
import com.inohub.travel.carservice.mapper.CarPackageMapper;
import com.inohub.travel.carservice.repo.*;
import com.inohub.travel.common.dto.PaginatedResponse;
import com.inohub.travel.common.entity.Destination;
import com.inohub.travel.common.exception.CarPackageCreationException;
import com.inohub.travel.common.exception.DuplicateCarPackageCarTypeException;
import com.inohub.travel.common.repo.DestinationRepo;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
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
        CarPackage carPackage = carPackageRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Car package not found"));
        carPackage.setIsActive(status);
        carPackageRepo.save(carPackage);
    }

    public void changeCarPackageSeasonStatus(long id, boolean status) {
        CarPackageSeasonPrice carPackageSeasonPrice = carPackageSeasonPriceRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Season price details not found"));
        carPackageSeasonPrice.setIsActive(status);
        carPackageSeasonPriceRepo.save(carPackageSeasonPrice);
    }

    @Transactional
    public void deleteCarPackage(long id) {
        CarPackage carPackage = carPackageRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Car package not found"));
        String title = carPackage.getTitle();
        List<CarPackageCarType> carPackageCarTypes = carPackageCarTypeRepo.findAllByCarPackage(carPackage);
        carPackageInclusionRepo.deleteAllByCarPackage(carPackage);
        carPackageItineraryRepo.deleteAllByCarPackage(carPackage);
        carPackageSeasonPriceRepo.deleteAllByCarPackageCarTypeIn(carPackageCarTypes);
        carPackageCarTypeRepo.deleteAllByCarPackage(carPackage);
        carPackageRepo.delete(carPackage);
        //delete the photo
        String folderName = "car-packages/" + title + "/";
        Bucket bucket = StorageClient.getInstance().bucket();
        Page<Blob> blobs = bucket.getStorage().list(
                bucket.getName(),
                Storage.BlobListOption.prefix(folderName)
        );
        List<BlobId> blobIds = new ArrayList<>();
        for (Blob blob : blobs.iterateAll()) {
            if (!blob.getName().equals(folderName)) { // skip pseudo-folder entry if present
                blobIds.add(blob.getBlobId());
            }
        }
        int BATCH = 10;
        for (int i = 0; i < blobIds.size(); i += BATCH) {
            int end = Math.min(i + BATCH, blobIds.size());
            List<BlobId> batch = blobIds.subList(i, end);
            List<Boolean> results = bucket.getStorage().delete(batch); // per-object success flags
        }
    }

    public PaginatedResponse<CarPackageDetailsListResponse> getAllCarPackages(Pageable pageable) {
        org.springframework.data.domain.Page<CarPackage> carPackagePage = carPackageRepo.findAll(pageable);
        List<CarPackageDetailsListResponse> carPackages = carPackagePage.getContent().stream().map(carPackageMapper::toCarPackageDetailsListResponse).toList();
        return new PaginatedResponse<>(
                carPackages,
                carPackagePage.getNumber(),
                carPackagePage.getSize(),
                carPackagePage.getTotalElements(),
                carPackagePage.getTotalPages(),
                carPackagePage.isLast()
        );
    }

    @Transactional
    public void updateCarPackage(@Valid UpdateCarPackageDTO updateCarPackageDTO) {
        CarPackage carPackage = carPackageRepo.findById(updateCarPackageDTO.getPackageId()).orElseThrow(() -> new IllegalArgumentException("Car package not found"));
        if (updateCarPackageDTO.getTitle() != null)
            carPackage.setTitle(updateCarPackageDTO.getTitle());
        if (updateCarPackageDTO.getDescription() != null)
            carPackage.setDescription(updateCarPackageDTO.getDescription());
        if (updateCarPackageDTO.getThumbnailUrl() != null)
            carPackage.setThumbnailUrl(updateCarPackageDTO.getThumbnailUrl());
        if (updateCarPackageDTO.getPickupLocation() != null)
            carPackage.setPickupLocation(updateCarPackageDTO.getPickupLocation());
        if (updateCarPackageDTO.getDropLocation() != null)
            carPackage.setDropLocation(updateCarPackageDTO.getDropLocation());
        if (updateCarPackageDTO.getDestination() != null) {
            DestinationDTO destinationDTO = updateCarPackageDTO.getDestination();
            Destination destination = destinationRepo.findByNameIgnoreCaseAndStateIgnoreCase(destinationDTO.getName(), destinationDTO.getState())
                    .orElseGet(() -> {
                        try {
                            return destinationRepo.save(carPackageMapper.toDestinationDTO(destinationDTO));
                        } catch (DataIntegrityViolationException e) {
                            return destinationRepo.findByNameIgnoreCaseAndStateIgnoreCase(destinationDTO.getName(), destinationDTO.getState()).orElseThrow();
                        }
                    });
            carPackage.setDestination(destination);
        }
        List<Long> deleteIncludeExcludeIds = new ArrayList<>();
        if (updateCarPackageDTO.getIncludedFeatures() != null) {
            updateCarPackageDTO.getIncludedFeatures().forEach(featureDTO -> {
                if (featureDTO.getDescription() == null)
                    deleteIncludeExcludeIds.add(featureDTO.getInclusionId());
                else {
                    if (featureDTO.getInclusionId() == null) {
                        CarPackageInclusion carPackageInclusion = new CarPackageInclusion();
                        carPackageInclusion.setType(InclusionType.INCLUDED);
                        carPackageInclusion.setDescription(featureDTO.getDescription());
                        carPackageInclusion.setCarPackage(carPackage);
                        carPackageInclusionRepo.save(carPackageInclusion);
                    } else {
                        try {
                            CarPackageInclusion carPackageInclusion = carPackageInclusionRepo.findById(featureDTO.getInclusionId()).orElseThrow(() -> new IllegalArgumentException("Car package inclusion not found"));
                            carPackageInclusion.setDescription(featureDTO.getDescription());
                            carPackageInclusionRepo.save(carPackageInclusion);
                        } catch (IllegalArgumentException e) {
                            log.error(e.getMessage());
                        }
                    }
                }
            });
        }
        if (updateCarPackageDTO.getExcludedFeatures() != null) {
            updateCarPackageDTO.getExcludedFeatures().forEach(featureDTO -> {
                if (featureDTO.getDescription() == null)
                    deleteIncludeExcludeIds.add(featureDTO.getInclusionId());
                else {
                    if (featureDTO.getInclusionId() == null) {
                        CarPackageInclusion carPackageInclusion = new CarPackageInclusion();
                        carPackageInclusion.setType(InclusionType.EXCLUDED);
                        carPackageInclusion.setDescription(featureDTO.getDescription());
                        carPackageInclusion.setCarPackage(carPackage);
                        carPackageInclusionRepo.save(carPackageInclusion);
                    } else {
                        try {
                            CarPackageInclusion carPackageInclusion = carPackageInclusionRepo.findById(featureDTO.getInclusionId()).orElseThrow(() -> new IllegalArgumentException("Car package inclusion not found"));
                            carPackageInclusion.setDescription(featureDTO.getDescription());
                            carPackageInclusionRepo.save(carPackageInclusion);
                        } catch (IllegalArgumentException e) {
                            log.error(e.getMessage());
                        }
                    }
                }
            });
        }
        if (!deleteIncludeExcludeIds.isEmpty())
            carPackageInclusionRepo.deleteAllByIdInBatch(deleteIncludeExcludeIds);
        if (updateCarPackageDTO.getItineraries() != null) {
            updateCarPackageDTO.getItineraries().forEach(itineraryDTO -> {
                try {
                    CarPackageItinerary carPackageItinerary = carPackageItineraryRepo.findById(itineraryDTO.getItineraryId()).orElseThrow(() -> new IllegalArgumentException("Car package itinerary not found"));
                    if (itineraryDTO.getTitle() != null)
                        carPackageItinerary.setTitle(itineraryDTO.getTitle());
                    if (itineraryDTO.getDescription() != null)
                        carPackageItinerary.setDescription(itineraryDTO.getDescription());
                    if (itineraryDTO.getImageUrl() != null)
                        carPackageItinerary.setImageUrl(itineraryDTO.getImageUrl());
                    carPackageItineraryRepo.save(carPackageItinerary);
                } catch (IllegalArgumentException e) {
                    log.error(e.getMessage());
                }
            });
        }
        if (updateCarPackageDTO.getCarDetails() != null) {
            updateCarPackageDTO.getCarDetails().forEach(carDetailDTO -> {
                try {
                    CarType existingCarType = carTypeRepo.findById(carDetailDTO.getCarId()).orElseThrow(() -> new IllegalArgumentException("Car type not found"));
                    CarType updatedCarType = null;
                    if (carDetailDTO.getCarType() != null && carDetailDTO.getCarName() != null)
                        updatedCarType = carTypeRepo.findByCarTypeAndCarNameIgnoreCase(carDetailDTO.getCarType(), carDetailDTO.getCarName()).orElse(null);
                    else if (carDetailDTO.getCarType() != null)
                        updatedCarType = carTypeRepo.findByCarTypeAndCarNameIgnoreCase(carDetailDTO.getCarType(), existingCarType.getCarName()).orElse(null);
                    else if (carDetailDTO.getCarName() != null)
                        updatedCarType = carTypeRepo.findByCarTypeAndCarNameIgnoreCase(existingCarType.getCarType(), carDetailDTO.getCarName()).orElse(null);
                    if (updatedCarType != null) {
                        CarPackageCarType carPackageCarType = carPackageCarTypeRepo.findByCarPackageAndCarType(carPackage, existingCarType);
                        if (carPackageCarType != null) {
                            carPackageCarType.setCarType(updatedCarType);
                            carPackageCarTypeRepo.save(carPackageCarType);
                            existingCarType = updatedCarType;
                        } else
                            log.error("No existing mapping found for Car Package {}, Car Type {}", carPackage.getId(), existingCarType.getId());
                    } else {
                        if (carDetailDTO.getCarType() != null)
                            existingCarType.setCarType(carDetailDTO.getCarType());
                        if (carDetailDTO.getCarName() != null)
                            existingCarType.setCarName(carDetailDTO.getCarName());
                    }
                    if (carDetailDTO.getCapacity() != null)
                        existingCarType.setCapacity(carDetailDTO.getCapacity());
                    if (carDetailDTO.getAcAvailable() != null)
                        existingCarType.setAcAvailable(carDetailDTO.getAcAvailable());
                    if (carDetailDTO.getLuggageCapacity() != null)
                        existingCarType.setLuggageCapacity(carDetailDTO.getLuggageCapacity());
                    if(carDetailDTO.getNotes() != null)
                        existingCarType.setNotes(carDetailDTO.getNotes());
                    carTypeRepo.save(existingCarType);
                    //for price update only price
                    if (carDetailDTO.getCarPrices() != null) {
                        List<CarPackageSeasonPrice> listOfCarSeasonPrices = new ArrayList<>();
                        carDetailDTO.getCarPrices().forEach(priceDTO -> {
                            CarPackageSeasonPrice carPackageSeasonPrice = carPackageSeasonPriceRepo.findById(priceDTO.getSeasonPriceId()).orElseThrow(() -> new IllegalArgumentException("Car package season price not found"));
                            if (priceDTO.getPrice() != null)
                                carPackageSeasonPrice.setPrice(priceDTO.getPrice());
                            listOfCarSeasonPrices.add(carPackageSeasonPrice);
                        });
                        carPackageSeasonPriceRepo.saveAll(listOfCarSeasonPrices);
                    }

                } catch (IllegalArgumentException e) {
                    log.error(e.getMessage());
                }
            });
        }

        carPackageRepo.save(carPackage);
    }

    @Transactional
    public void updateCarPackagePrice(Long carPackageId, Long carId, List<SeasonPriceDTO> updateCarPriceDTOs) {
        CarPackage carPackage = carPackageRepo.findById(carPackageId).orElseThrow(() -> new IllegalArgumentException("Car package not found"));
        CarType carType = carTypeRepo.findById(carId).orElseThrow(() -> new IllegalArgumentException("Car type not found"));
        CarPackageCarType carPackageCarType = carPackageCarTypeRepo.findByCarPackageAndCarType(carPackage, carType);
        List<CarPackageSeasonPrice> listOfOldCarSeasonPrices = carPackageSeasonPriceRepo.findByCarPackageCarTypeAndValidToIsNull(carPackageCarType);
        listOfOldCarSeasonPrices.forEach(carPackageSeasonPrice -> {carPackageSeasonPrice.setValidTo(LocalDateTime.now());});
        carPackageSeasonPriceRepo.saveAll(listOfOldCarSeasonPrices);
        int startMonth = updateCarPriceDTOs.stream().mapToInt(SeasonPriceDTO::getStartMonth).min().orElseThrow(() -> new IllegalArgumentException("No season prices provided"));
        int endMonth = updateCarPriceDTOs.stream().mapToInt(SeasonPriceDTO::getEndMonth).max().orElseThrow(() -> new IllegalArgumentException("No season prices provided"));
        if (startMonth != 1 || endMonth != 12) {
            throw new IllegalArgumentException("Season prices must cover from month 1 to month 12");
        }
        List<CarPackageSeasonPrice> carPackageSeasonPrices = updateCarPriceDTOs.stream().map(carPackageMapper::toCarPackageSeasonPrice).peek(carPackageSeasonPrice -> carPackageSeasonPrice.setCarPackageCarType(carPackageCarType)).toList();
        carPackageSeasonPriceRepo.saveAll(carPackageSeasonPrices);
    }

    @Transactional
    public void removeCarFromPackage(Long carPackageId, Long carId) {
        CarPackage carPackage = carPackageRepo.findById(carPackageId).orElseThrow(() -> new IllegalArgumentException("Car package not found"));
        CarType carType = carTypeRepo.findById(carId).orElseThrow(() -> new IllegalArgumentException("Car type not found"));
        CarPackageCarType carPackageCarType = carPackageCarTypeRepo.findByCarPackageAndCarType(carPackage, carType);
        if (carPackageCarType != null) {
            List<CarPackageSeasonPrice> listOfOldCarSeasonPrices = carPackageSeasonPriceRepo.findByCarPackageCarTypeAndValidToIsNull(carPackageCarType);
            listOfOldCarSeasonPrices.forEach(carPackageSeasonPrice -> {carPackageSeasonPrice.setValidTo(LocalDateTime.now());});
            carPackageSeasonPriceRepo.saveAll(listOfOldCarSeasonPrices);
            carPackageCarType.setIsActive(false);
            carPackageCarTypeRepo.save(carPackageCarType);
        }
    }

    @Transactional
    public void addCarToCarPackage(Long carPackageId, @Valid CarTypeDTO carTypeDTO) {
        try {
            //validate 12 months price data is present
            List<SeasonPriceDTO> seasonPriceDTOS = carTypeDTO.getPrices();
            int startMonth = seasonPriceDTOS.stream().mapToInt(SeasonPriceDTO::getStartMonth).min().orElseThrow(() -> new IllegalArgumentException("No season prices provided"));
            int endMonth = seasonPriceDTOS.stream().mapToInt(SeasonPriceDTO::getEndMonth).max().orElseThrow(() -> new IllegalArgumentException("No season prices provided"));
            if (startMonth != 1 || endMonth != 12) {
                throw new IllegalArgumentException("Season prices must cover from month 1 to month 12");
            }
            //getting or creating a car type
            CarType carType = carTypeRepo.findByCarTypeAndCarNameIgnoreCase(carTypeDTO.getCarType(), carTypeDTO.getCarName()).orElseGet(
                    () -> {
                        try {
                            return carTypeRepo.save(carPackageMapper.toCarType(carTypeDTO));
                        } catch (DataIntegrityViolationException e) {
                            return carTypeRepo.findByCarTypeAndCarNameIgnoreCase(carTypeDTO.getCarType(), carTypeDTO.getCarName()).orElseThrow();
                        }
                    });
            CarPackage carPackage = carPackageRepo.findById(carPackageId).orElseThrow(() -> new IllegalArgumentException("Car package not found"));
            //save car type and car package mapping
            CarPackageCarType carPackageCarType = new CarPackageCarType();
            carPackageCarType.setCarPackage(carPackage);
            carPackageCarType.setCarType(carType);
            CarPackageCarType savedCarPackageCarType = carPackageCarTypeRepo.save(carPackageCarType);
            //save price mapping per month
            List<CarPackageSeasonPrice> carPackageSeasonPrices = carTypeDTO.getPrices().stream().map(carPackageMapper::toCarPackageSeasonPrice).peek(carPackageSeasonPrice -> carPackageSeasonPrice.setCarPackageCarType(savedCarPackageCarType)).toList();
            carPackageSeasonPriceRepo.saveAll(carPackageSeasonPrices);
        } catch (IllegalArgumentException e) {
            log.error("Failed to add new car type to package: {}", e.getMessage());
            throw e;
        } catch (DataIntegrityViolationException e) {
            throw new DuplicateCarPackageCarTypeException("Car Package with CarType already exists");
        }
    }
}
