package com.example.travelbookingbackend.partnerService.mapper;

import com.example.travelbookingbackend.partnerService.dto.PartnerRegistrationRequest;
import com.example.travelbookingbackend.partnerService.entity.Partner;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PartnerRegistrationRequestMapper {
    Partner toEntity(PartnerRegistrationRequest partnerRegistrationRequest);
}
