package com.example.travelbookingbackend.hotelservice.mapper;

import com.example.travelbookingbackend.common.dto.PaginatedResponse;
import com.example.travelbookingbackend.common.entity.Location;
import com.example.travelbookingbackend.common.enums.MediaType;
import com.example.travelbookingbackend.hotelservice.dto.*;

import com.example.travelbookingbackend.hotelservice.entity.Hotel;

import com.example.travelbookingbackend.hotelservice.entity.HotelMedia;
import com.example.travelbookingbackend.hotelservice.entity.HotelTag;
import com.example.travelbookingbackend.hotelservice.entity.NearbyAttraction;
import com.example.travelbookingbackend.userquery.dto.ResponseUserQueryDTO;
import com.example.travelbookingbackend.userquery.entity.UserQuery;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.data.domain.Page;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Mapper(componentModel = "spring")
public interface HotelMapper {

    @Mapping(target = "rooms", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "partner", ignore = true)
    @Mapping(target = "location", ignore = true)
    @Mapping(target = "tags", ignore = true)
    @Mapping(target = "amenities", ignore = true)
    @Mapping(target = "mediaList", ignore = true) // handled manually
    @Mapping(target = "nearbyAttractions", ignore = true) // handled manually
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Hotel toHotelEntity(CreateHotelRequest request);

    @Mapping(target = "id", ignore = true)
    Location toLocationEntity(LocationDTO dto);


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "hotel", ignore = true)
    NearbyAttraction toNearbyAttractionEntity(NearbyAttractionDTO dto);

    @Mapping(source = "mediaList", target = "imageUrls", qualifiedByName = "mapImages")
    @Mapping(source = "mediaList", target = "videoUrl", qualifiedByName = "mapVideo")
    @Mapping(source = "tags", target = "tags", qualifiedByName = "mapTags")
    @Mapping(source = "amenities", target = "amenities")
    HotelResponseDTO toHotelResponseDTO(Hotel hotel);

    @Mapping(source = "mediaList", target = "imageUrls", qualifiedByName = "mapImages")
    @Mapping(source = "mediaList", target = "videoUrl", qualifiedByName = "mapVideo")
    @Mapping(source = "tags", target = "tags", qualifiedByName = "mapTags")
    @Mapping(source = "amenities", target = "amenities")
    @Mapping(target = "rooms", ignore = true)
    PublicHotelResponseDTO toPublicHotelResponseDTO(Hotel hotel);

    @Named("mapImages")
    default List<String> mapImages(List<HotelMedia> mediaList) {
        return mediaList.stream()
                .filter(media -> media.getType() == MediaType.IMAGE)
                .map(HotelMedia::getMediaUrl)
                .toList();
    }

    @Named("mapVideo")
    default String mapVideo(List<HotelMedia> mediaList) {
        return mediaList.stream()
                .filter(media -> media.getType() == MediaType.VIDEO)
                .map(HotelMedia::getMediaUrl)
                .findFirst().orElse(null);
    }

    @Named("mapTags")
    default List<String> mapTags(Set<HotelTag> tags) {
        return tags.stream().map(HotelTag::getName).toList();
    }

    // Custom mapping method to transform MediaDTO to List<HotelMedia>
    default List<HotelMedia> mapMedia(MediaDTO mediaDTO) {
        List<HotelMedia> mediaList = new ArrayList<>();

        if (mediaDTO.getImageUrls() != null) {
            for (String imageUrl : mediaDTO.getImageUrls()) {
                HotelMedia image = new HotelMedia();
                image.setMediaUrl(imageUrl);
                image.setType(MediaType.IMAGE);
                mediaList.add(image);
            }
        }

        if (mediaDTO.getVideoUrl() != null && !mediaDTO.getVideoUrl().isBlank()) {
            HotelMedia video = new HotelMedia();
            video.setMediaUrl(mediaDTO.getVideoUrl());
            video.setType(MediaType.VIDEO);
            mediaList.add(video);
        }

        return mediaList;
    }

    //for search
    @Mapping(target = "description", source = "about")
    @Mapping(source = "location.state", target = "state")
    @Mapping(source = "location.district", target = "district")
    @Mapping(source = "location.city", target = "city")
    @Mapping(source = "location.area", target = "area")
    @Mapping(source = "location.pincode", target = "pincode")
    @Mapping(target = "photoUrls", expression = "java(getFirstFiveImageUrls(hotel))")
    @Mapping(target = "startingPrice", expression = "java(getStartingRoomPrice(hotel))")
    @Mapping(target = "available", ignore = true)// Will be set in service
    @Mapping(target = "tags", ignore = true)
    HotelSearchResultDTO toHotelSearchResultDTO(Hotel hotel);

    default List<String> getFirstFiveImageUrls(Hotel hotel) {
        return hotel.getMediaList().stream()
                .filter(media -> media.getType().equals(MediaType.IMAGE))
                .limit(5)
                .map(HotelMedia::getMediaUrl)
                .toList();
    }

    default double getStartingRoomPrice(Hotel hotel) {
        return hotel.getRooms().stream()
                .map(room -> room.getPricePerNight().doubleValue())
                .min(Double::compareTo)
                .orElse(0.0);
    }


}
