package com.example.travelbookingbackend.partnerservice.mapper;

import com.example.travelbookingbackend.partnerservice.dto.PartnerRegistrationRequest;
import com.example.travelbookingbackend.partnerservice.entity.Partner;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PartnerRegistrationRequestMapper {
    Partner toEntity(PartnerRegistrationRequest partnerRegistrationRequest);
}
