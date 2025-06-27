package com.example.travelbookingbackend.partnerservice.mapper;

import com.example.travelbookingbackend.partnerservice.dto.PublicPartnerResponse;
import com.example.travelbookingbackend.partnerservice.entity.Partner;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PublicPartnerResponseMapper {
    @Mapping(target = "uid", source = "user.uid")
    @Mapping(target = "address", source = "user.address")
    @Mapping(target = "phoneNumber", source = "user.phoneNumber")
    @Mapping(target = "email", source = "user.email")
    PublicPartnerResponse toPublicPartnerResponse(Partner partner);
}
