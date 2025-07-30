package com.inohub.travel.hotelservice.service;

import com.inohub.travel.common.exception.UnAuthorizedAccessException;
import com.inohub.travel.hotelservice.dto.CreateRoomRequest;
import com.inohub.travel.hotelservice.dto.RoomResponseDTO;
import com.inohub.travel.hotelservice.dto.UpdateRoomRequest;
import com.inohub.travel.hotelservice.entity.Hotel;
import com.inohub.travel.hotelservice.entity.Room;
import com.inohub.travel.hotelservice.mapper.RoomMapper;
import com.inohub.travel.hotelservice.repo.HotelRepo;
import com.inohub.travel.hotelservice.repo.RoomRepo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PartnerRoomService {
    private final RoomRepo roomRepo;
    private final HotelRepo hotelRepo;
    private final RoomMapper roomMapper;
    @Transactional
    public void addRooms(String uid, Long hotelId, List<CreateRoomRequest> request) {
        // 1. Validate hotel
        Hotel hotel = hotelRepo.findById(hotelId)
                //todo:need custom exception
                .orElseThrow(() -> new IllegalArgumentException("Hotel not found"));
        if (!hotel.getPartner().getId().equals(uid)) {
            throw new UnAuthorizedAccessException("You cannot add room for this hotel");
        }
        List<Room> roomList = new ArrayList<>();
        for(CreateRoomRequest roomRequest : request) {
            if (roomRepo.existsByHotelIdAndNameIgnoreCase(hotelId, roomRequest.getName())) {
                //todo:need custom exception
                throw new IllegalArgumentException("Room with name '" + roomRequest.getName() + "' already exists in this hotel.");
            }
            //2.Map
            Room room = roomMapper.toEntity(roomRequest);
            room.setHotel(hotel);
            roomList.add(room);
        }
        // 3.Save all list
        roomRepo.saveAll(roomList);

    }


    public List<RoomResponseDTO> getRooms(String uid, Long hotelId) {
        Hotel hotel = hotelRepo.findById(hotelId)
                //todo:need custom exception
                .orElseThrow(() -> new IllegalArgumentException("Hotel not found"));
        List<Room> rooms = roomRepo.findByHotelId(hotelId);
        return roomMapper.toDtoList(rooms);
    }

    @Transactional
    public RoomResponseDTO updateRoom(String partnerId, Long roomId, UpdateRoomRequest request) {
        Room room = roomRepo.findById(roomId)
                .orElseThrow(() -> new IllegalArgumentException("Room not found"));

        if (!room.getHotel().getPartner().getId().equals(partnerId)) {
            throw new UnAuthorizedAccessException("You cannot update this room");
        }

        if (request.getName() != null) {
            if (roomRepo.existsByHotelIdAndNameIgnoreCase(room.getHotel().getId(), request.getName()))
                //todo:need custom exception
                throw new IllegalArgumentException("Room with name '" + request.getName() + "' already exists in this hotel.");
            room.setName(request.getName());
        }

        if (request.getMaxOccupancy() != null) {
            room.setMaxOccupancy(request.getMaxOccupancy());
        }

        if (request.getFeatures() != null) {
            room.setFeatures(request.getFeatures());
        }

        if (request.getPricePerNight() != null) {
            room.setPricePerNight(BigDecimal.valueOf(request.getPricePerNight()));
        }

        if (request.getTotalRooms() != null) {
            room.setTotalRooms(request.getTotalRooms());
        }

        if (request.getImageUrls() != null) {
            room.setImageUrls(request.getImageUrls());
        }

        return roomMapper.toRoomResponseDTO(roomRepo.save(room));
    }

    @Transactional
    public void deleteRoom(String partnerId, Long roomId) {
        Room room = roomRepo.findById(roomId)
                .orElseThrow(() -> new IllegalArgumentException("Room not found"));
        if (!room.getHotel().getPartner().getId().equals(partnerId)) {
            throw new UnAuthorizedAccessException("You are not authorized to delete this room");
        }
        roomRepo.delete(room);
    }

}
