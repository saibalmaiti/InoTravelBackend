package com.inohub.travel.adminservice.mapper;

import com.inohub.travel.adminservice.dto.PartnerReviewDTO;
import com.inohub.travel.partnerservice.entity.Partner;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PartnerReviewDTOMapper {
    @Mapping(target = "name", source = "user.name")
    @Mapping(target = "email", source = "user.email")
    @Mapping(target = "phoneNumber", source = "user.phoneNumber")
    @Mapping(target = "address", source = "user.address")
    @Mapping(target = "imageUrl", source = "user.imageUrl")
    @Mapping(target = "submittedAt", source = "createdAt")
    PartnerReviewDTO toPartnerReviewDTO(Partner partner);
}
