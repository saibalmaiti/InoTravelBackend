package com.inohub.travel.adminservice.mapper;

import com.inohub.travel.adminservice.dto.PartnerApprovalResponse;
import com.inohub.travel.partnerservice.entity.Partner;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PartnerApprovalResponseMapper {
    @Mapping(target = "email", source = "user.email")
    PartnerApprovalResponse toPartnerApprovalResponse(Partner partner);
}
