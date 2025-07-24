package com.example.travelbookingbackend.hotelservice.service;

import com.example.travelbookingbackend.common.entity.Location;
import com.example.travelbookingbackend.common.enums.MediaType;
import com.example.travelbookingbackend.common.enums.PartnerStatus;
import com.example.travelbookingbackend.common.enums.Role;
import com.example.travelbookingbackend.common.exception.*;
import com.example.travelbookingbackend.common.repo.LocationRepo;
import com.example.travelbookingbackend.hotelservice.dto.CreateHotelRequest;
import com.example.travelbookingbackend.hotelservice.dto.HotelResponseDTO;
import com.example.travelbookingbackend.hotelservice.dto.LocationDTO;
import com.example.travelbookingbackend.hotelservice.dto.UpdateHotelRequest;
import com.example.travelbookingbackend.hotelservice.entity.*;
import com.example.travelbookingbackend.hotelservice.mapper.HotelMapper;
import com.example.travelbookingbackend.hotelservice.repo.AmenityRepo;
import com.example.travelbookingbackend.hotelservice.repo.HotelRepo;
import com.example.travelbookingbackend.hotelservice.repo.HotelTagRepo;
import com.example.travelbookingbackend.partnerservice.entity.Partner;
import com.example.travelbookingbackend.partnerservice.repository.PartnerRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PartnerHotelService {
    private final PartnerRepository partnerRepository;
    private final LocationRepo locationRepo;
    private final HotelTagRepo hotelTagRepo;
    private final AmenityRepo amenityRepo;
    private final HotelMapper hotelMapper;
    private final HotelRepo hotelRepo;

    @Transactional
    public long createHotel(CreateHotelRequest createHotelRequest, String uid) {
        //1. Get Partner details and validate if partner is verified
        Partner partner = partnerRepository.findById(uid).orElseThrow(
                ()-> new PartnerDoesNotExsistException("Partner with this token does not exists"));
        if(!partner.getStatus().equals(PartnerStatus.APPROVED) || (!partner.getUser().getRole().equals(Role.PARTNER) && !partner.getUser().getRole().equals(Role.ADMIN))){
            throw new ParnterNotVerifiedException("Partner is not verified");
        }

        // 2. Handle Location (check existing or create new)
        Location location = locationRepo.findByStateAndDistrictAndCityAndAreaAndPincode(
                createHotelRequest.getLocation().getState(),
                createHotelRequest.getLocation().getDistrict(),
                createHotelRequest.getLocation().getCity(),
                createHotelRequest.getLocation().getArea(),
                createHotelRequest.getLocation().getPincode()
        ).orElseGet(() -> {
            Location newLoc = hotelMapper.toLocationEntity(createHotelRequest.getLocation());
            return locationRepo.save(newLoc);
        });

        // 3. Map Hotel base fields
        Hotel hotel = hotelMapper.toHotelEntity(createHotelRequest);
        hotel.setPartner(partner);
        hotel.setLocation(location);

        // 4. Set Tags
        List<HotelTag> tags = hotelTagRepo.findAllById(createHotelRequest.getTagIds());
        if (tags.size() != createHotelRequest.getTagIds().size())
            throw new HotelTagNotExsistException("Some hotel tags not found");
        hotel.setTags(new HashSet<>(tags));

        // 5. Set Amenities
        List<Amenity> amenities = amenityRepo.findAllById(createHotelRequest.getAmenityIds());
        if (amenities.size() != createHotelRequest.getAmenityIds().size())
            throw new AmenityNotExsistException("Some amenities not found");
        hotel.setAmenities(new HashSet<>(amenities));

        // 6. Set Media (and set hotel reference)
        List<HotelMedia> mediaEntities = hotelMapper.mapMedia(createHotelRequest.getMedia());
        mediaEntities.forEach(media -> media.setHotel(hotel));
        hotel.setMediaList(mediaEntities);


        // 7. Set Nearby Attractions (and set hotel reference)
        List<NearbyAttraction> attractions = createHotelRequest.getNearbyAttractions().stream()
                .map(dto -> {
                    NearbyAttraction attraction = hotelMapper.toNearbyAttractionEntity(dto);
                    attraction.setHotel(hotel);
                    return attraction;
                }).toList();
        hotel.setNearbyAttractions(attractions);

        Hotel savedHotel =  hotelRepo.save(hotel);
        return savedHotel.getId();
    }

    public List<HotelResponseDTO> getHotelsByPartner(String partnerId) {
        List<Hotel> hotels = hotelRepo.findByPartnerId(partnerId);
        return hotels.stream()
                .map(hotelMapper::toHotelResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public HotelResponseDTO updateHotel(Long hotelId, String uid, @Valid UpdateHotelRequest request) {
        Hotel hotel = hotelRepo.findById(hotelId)
                //todo:handel with custom exception
                .orElseThrow(() -> new IllegalArgumentException("Hotel not found"));

        if (!hotel.getPartner().getId().equals(uid)) {
            throw new UnAuthorizedAccessException("You cannot update this hotel");
        }
        if (request.getName() != null) hotel.setName(request.getName());
        if (request.getAbout() != null) hotel.setAbout(request.getAbout());
        if (request.getAddress() != null) hotel.setAddress(request.getAddress());
        if (request.getLatitude() != null) hotel.setLatitude(request.getLatitude());
        if (request.getLongitude() != null) hotel.setLongitude(request.getLongitude());

        //location update
        if (request.getLocation() != null) {
            LocationDTO loc = request.getLocation();
            Location location = locationRepo.findByStateAndDistrictAndCityAndAreaAndPincode(
                    loc.getState(), loc.getDistrict(), loc.getCity(), loc.getArea(), loc.getPincode()
            ).orElseGet(() -> {
                Location newLoc = new Location();
                newLoc.setState(loc.getState());
                newLoc.setDistrict(loc.getDistrict());
                newLoc.setCity(loc.getCity());
                newLoc.setPincode(loc.getPincode());
                return locationRepo.save(newLoc);
            });
            hotel.setLocation(location);
        }

        if (request.getAmenityIds() != null) {
            Set<Amenity> amenities = new HashSet<>(amenityRepo.findAllById(request.getAmenityIds()));
            if (amenities.size() != request.getAmenityIds().size())
                throw new AmenityNotExsistException("Some amenities not found");
            hotel.setAmenities(amenities);
        }

        if (request.getTagIds() != null) {
            Set<HotelTag> tags = new HashSet<>(hotelTagRepo.findAllById(request.getTagIds()));
            if (tags.size() != request.getTagIds().size())
                throw new HotelTagNotExsistException("Some hotel tags not found");
            hotel.setTags(tags);
        }

        if (request.getNearbyAttractions() != null) {
            hotel.getNearbyAttractions().clear();
            List<NearbyAttraction> attractions = request.getNearbyAttractions().stream()
                    .map(dto -> new NearbyAttraction(null, dto.getName(), dto.getType(), dto.getDistance(), hotel))
                    .toList();
            hotel.getNearbyAttractions().addAll(attractions);
        }

        if (request.getMedia() != null) {
            log.info("Updating hotel media");
            hotel.getMediaList().clear();

            if (request.getMedia().getImageUrls() != null) {
                request.getMedia().getImageUrls().forEach(url -> {
                    hotel.getMediaList().add(new HotelMedia(null, url, MediaType.IMAGE, hotel));
                });
            }

            if (request.getMedia().getVideoUrl() != null && !request.getMedia().getVideoUrl().isBlank()) {
                hotel.getMediaList().add(new HotelMedia(null, request.getMedia().getVideoUrl(), MediaType.VIDEO, hotel));
            }
        }
        Hotel updatedHotel = hotelRepo.save(hotel);
        return hotelMapper.toHotelResponseDTO(updatedHotel);
    }

    @Transactional
    public void deleteHotel(Long hotelId, String uid) {
        Hotel hotel = hotelRepo.findById(hotelId)
                //todo:handel with custom exception
                .orElseThrow(() -> new IllegalArgumentException("Hotel not found"));

        if (!hotel.getPartner().getId().equals(uid)) {
            throw new UnAuthorizedAccessException("You are not authorized to delete this hotel");
        }
        hotelRepo.delete(hotel);
    }
}
