package com.example.travelbookingbackend.adminservice.mapper;

import com.example.travelbookingbackend.adminservice.dto.PartnerApprovalResponse;
import com.example.travelbookingbackend.partnerservice.entity.Partner;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PartnerApprovalResponseMapper {
    @Mapping(target = "email", source = "user.email")
    PartnerApprovalResponse toPartnerApprovalResponse(Partner partner);
}
