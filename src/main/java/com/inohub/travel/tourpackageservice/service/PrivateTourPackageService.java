package com.inohub.travel.tourpackageservice.service;

import com.inohub.travel.common.dto.PaginatedResponse;
import com.inohub.travel.common.enums.QueryStatus;
import com.inohub.travel.common.enums.QueryType;
import com.inohub.travel.tourpackageservice.dto.CreateTourBookingQueryDTO;
import com.inohub.travel.tourpackageservice.entity.TourPackage;
import com.inohub.travel.tourpackageservice.entity.TourPackageSeasonPrice;
import com.inohub.travel.tourpackageservice.entity.TourPackageType;
import com.inohub.travel.tourpackageservice.repo.TourPackageRepo;
import com.inohub.travel.userquery.dto.CreateUserQueryDTO;
import com.inohub.travel.userquery.dto.ResponseUserQueryDTO;
import com.inohub.travel.userquery.entity.UserQuery;
import com.inohub.travel.userquery.mapper.ResponseUserQueryMapper;
import com.inohub.travel.userquery.repository.UserQueryRepo;
import com.inohub.travel.userquery.service.UserQueryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PrivateTourPackageService {
    private final TourPackageRepo tourPackageRepo;
    private final UserQueryService userQueryService;
    private final UserQueryRepo userQueryRepo;
    private final ResponseUserQueryMapper responseUserQueryMapper;

    public ResponseUserQueryDTO createTourBookingQuery(@Valid CreateTourBookingQueryDTO createTourBookingQueryDTO, String tokenUid) {
        Integer journeyMonth = createTourBookingQueryDTO.getJourneyDate().getMonthValue();
        TourPackage tourPackage = tourPackageRepo.findById(createTourBookingQueryDTO.getPackageId()).orElseThrow(() -> new IllegalArgumentException("Package Doesn't Exists"));
        TourPackageType filteredPackageType = tourPackage.getTourPackageTypes().stream().filter(tourPackageType -> tourPackageType.getTourType() == createTourBookingQueryDTO.getTourType()).findFirst().orElseThrow(() -> new IllegalArgumentException("Package Type Doesn't Exist for the Package"));
        TourPackageSeasonPrice filteredSeasonPrice = filteredPackageType.getTourPackageSeasonPrices().stream().filter(tourPackageSeasonPrice ->
                ((tourPackageSeasonPrice.getStartMonth() <= journeyMonth && tourPackageSeasonPrice.getEndMonth() >= journeyMonth) && tourPackageSeasonPrice.getIsActive())).findFirst().orElseThrow(() -> new IllegalArgumentException("Package Not available for the time selected"));
        String subject = "Booking Enquiry for: " + tourPackage.getTitle();
        String messageTemplate = """
                I am interested in booking the "{Tour Package Name}" package.
                
                Details:
                Preferred Travel Date(s): {dd/MM/yyyy},
                Number of Travelers: {persons},
                Package Type: {packageType},
                Any special requirements: {specialRequest}
                
                ---ADMIN_META---
                Shown price: {shownPrice}
                """;
        String message = messageTemplate
                .replace("{Tour Package Name}", tourPackage.getTitle())
                .replace("{dd/MM/yyyy}", createTourBookingQueryDTO.getJourneyDate().toString())
                .replace("{persons}", createTourBookingQueryDTO.getNoOfPeople().toString())
                .replace("{packageType}", createTourBookingQueryDTO.getTourType().toString())
                .replace("{specialRequest}", createTourBookingQueryDTO.getNote() != null? createTourBookingQueryDTO.getNote() : "No Special Request.")
                .replace("{shownPrice}", filteredSeasonPrice.getPrice().toString());
        CreateUserQueryDTO createUserQueryDTO = new CreateUserQueryDTO();
        createUserQueryDTO.setSubject(subject);
        createUserQueryDTO.setMessage(message);
        ResponseUserQueryDTO responseUserQueryDTO = userQueryService.createQuery(createUserQueryDTO, tokenUid, QueryType.PACKAGE);
        responseUserQueryDTO.setMessage(responseUserQueryDTO.getMessage().split("---ADMIN_META---")[0]);
        return responseUserQueryDTO;
    }

    public PaginatedResponse<ResponseUserQueryDTO> getTourBookingQuery(String uid, int page, int size, QueryStatus queryStatus) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<UserQuery> queryPage;
        if (queryStatus == null)
            queryPage = userQueryRepo.findByUser_UidAndQueryType(uid, QueryType.PACKAGE, pageable);
        else
            queryPage = userQueryRepo.findByUser_UidAndStatusAndQueryType(uid, queryStatus, QueryType.PACKAGE, pageable);
        PaginatedResponse<ResponseUserQueryDTO> paginatedResponseUserQueryDTO = responseUserQueryMapper.toPaginatedResponse(queryPage);
        List<ResponseUserQueryDTO> data = paginatedResponseUserQueryDTO.getContent().stream().peek(responseUserQueryDTO -> {
            if(responseUserQueryDTO.getMessage().contains("---ADMIN_META---"))
                responseUserQueryDTO.setMessage(responseUserQueryDTO.getMessage().split("---ADMIN_META---")[0]);
        }).toList();
        paginatedResponseUserQueryDTO.setContent(data);
        return paginatedResponseUserQueryDTO;
    }
}
