package com.inohub.travel.partnerservice.service;

import com.inohub.travel.carpickupservice.entity.PickUpCarDetails;
import com.inohub.travel.carpickupservice.repo.PickUpCarRepo;
import com.inohub.travel.common.exception.PartnerDoesNotExsistException;
import com.inohub.travel.common.exception.ResourceNotFoundException;
import com.inohub.travel.common.exception.UnAuthorizedAccessException;
import com.inohub.travel.partnerservice.dto.AddCarRequest;
import com.inohub.travel.partnerservice.dto.CarDetailsDTO;
import com.inohub.travel.partnerservice.dto.UpdateCarRequest;
import com.inohub.travel.partnerservice.entity.CarDetails;
import com.inohub.travel.partnerservice.entity.Partner;
import com.inohub.travel.partnerservice.mapper.CarDetailsMapper;
import com.inohub.travel.partnerservice.repository.CarDetailsRepo;
import com.inohub.travel.partnerservice.repository.PartnerRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PartnerCarService {
    private final CarDetailsRepo carDetailsRepo;
    private final CarDetailsMapper carDetailsMapper;
    private final PartnerRepository partnerRepository;
    private final PickUpCarRepo pickUpCarRepo;

    public void addCar(@Valid AddCarRequest addCarRequest, String partnerId) {
        Partner partner = partnerRepository.findById(partnerId).orElseThrow(()-> new PartnerDoesNotExsistException("Partner not found"));
        CarDetails carDetails = carDetailsMapper.toCarDetails(addCarRequest);
        carDetails.setPartner(partner);
        carDetailsRepo.save(carDetails);
    }

    public List<CarDetailsDTO> getAllCars(String partnerId) {
        Partner partner = partnerRepository.findById(partnerId).orElseThrow(()-> new PartnerDoesNotExsistException("Partner not found"));
        List<CarDetails> carDetailsList = carDetailsRepo.findAllByPartner(partner);
        if(!carDetailsList.isEmpty())
            return carDetailsList.stream().map(carDetails -> {
                CarDetailsDTO carDetailsDTO = carDetailsMapper.toCarDetailsDTO(carDetails);
                PickUpCarDetails pickUpCarDetails = pickUpCarRepo.findById(carDetails.getId()).orElse(null);
                carDetailsDTO.setIsPickUpActive(pickUpCarDetails != null);
                if(pickUpCarDetails != null) {
                    carDetailsDTO.setIsPickUpAvailable(pickUpCarDetails.getIsAvailable());
                }
                return carDetailsDTO;
            }).toList();
        return List.of();
    }

    public CarDetails getCarById(Long carId, String partnerId) {
        Partner partner = partnerRepository.findById(partnerId).orElseThrow(()-> new PartnerDoesNotExsistException("Partner not found"));
        CarDetails carDetails = carDetailsRepo.findById(carId).orElseThrow(()-> new ResourceNotFoundException("Car not found"));
        return carDetails;
    }

    public void updateCarDetails(String partnerId, UpdateCarRequest updateCarRequest) {
        Partner partner = partnerRepository.findById(partnerId).orElseThrow(()-> new PartnerDoesNotExsistException("Partner not found"));
        CarDetails carDetails = carDetailsRepo.findById(updateCarRequest.getCarId()).orElseThrow(()-> new ResourceNotFoundException("Car not found"));
        if(!carDetails.getPartner().equals(partner))
            throw new UnAuthorizedAccessException("The car does not belong to the partner");
        if(updateCarRequest.getDriverLicenseNumber() != null)
            carDetails.setDriverLicenseNumber(updateCarRequest.getDriverLicenseNumber());
        if (updateCarRequest.getDriverPhoneNumber() != null)
            carDetails.setDriverPhoneNumber(updateCarRequest.getDriverPhoneNumber());
        if(updateCarRequest.getDriverName() != null)
            carDetails.setDriverName(updateCarRequest.getDriverName());
        if(updateCarRequest.getAcAvailable() != null)
            carDetails.setAcAvailable(updateCarRequest.getAcAvailable());
        if(updateCarRequest.getCarPlateNumber() != null)
            carDetails.setCarPlateNumber(updateCarRequest.getCarPlateNumber());
        if(updateCarRequest.getCarModel() != null)
            carDetails.setCarModel(updateCarRequest.getCarModel());
        if (updateCarRequest.getCarType() != null)
            carDetails.setCarType(updateCarRequest.getCarType());
        carDetailsRepo.save(carDetails);
    }

    public void updateActiveStatus(String partnerId, Long carId) {
        Partner partner = partnerRepository.findById(partnerId).orElseThrow(()-> new PartnerDoesNotExsistException("Partner not found"));
        CarDetails carDetails = carDetailsRepo.findById(carId).orElseThrow(()-> new ResourceNotFoundException("Car not found"));
        if(!carDetails.getPartner().equals(partner))
            throw new UnAuthorizedAccessException("The car does not belong to the partner");
        Boolean currentStatus = carDetails.getIsActive();
        carDetails.setIsActive(!currentStatus);
        carDetailsRepo.save(carDetails);
    }
}
