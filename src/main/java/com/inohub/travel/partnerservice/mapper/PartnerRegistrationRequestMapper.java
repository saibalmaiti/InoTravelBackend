package com.inohub.travel.partnerservice.mapper;

import com.inohub.travel.partnerservice.dto.PartnerRegistrationRequest;
import com.inohub.travel.partnerservice.entity.Partner;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PartnerRegistrationRequestMapper {
    Partner toEntity(PartnerRegistrationRequest partnerRegistrationRequest);
}
