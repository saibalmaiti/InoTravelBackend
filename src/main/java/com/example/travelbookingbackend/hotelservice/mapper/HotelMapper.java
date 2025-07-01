package com.example.travelbookingbackend.hotelservice.mapper;

import com.example.travelbookingbackend.common.entity.Location;
import com.example.travelbookingbackend.common.enums.MediaType;
import com.example.travelbookingbackend.hotelservice.dto.*;

import com.example.travelbookingbackend.hotelservice.entity.Hotel;

import com.example.travelbookingbackend.hotelservice.entity.HotelMedia;
import com.example.travelbookingbackend.hotelservice.entity.HotelTag;
import com.example.travelbookingbackend.hotelservice.entity.NearbyAttraction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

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
}
