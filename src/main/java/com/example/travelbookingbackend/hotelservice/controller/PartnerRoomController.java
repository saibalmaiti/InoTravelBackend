package com.example.travelbookingbackend.hotelservice.controller;

import com.example.travelbookingbackend.hotelservice.dto.CreateRoomRequest;
import com.example.travelbookingbackend.hotelservice.dto.RoomResponseDTO;
import com.example.travelbookingbackend.hotelservice.dto.UpdateRoomRequest;
import com.example.travelbookingbackend.hotelservice.repo.RoomRepo;
import com.example.travelbookingbackend.hotelservice.service.PartnerRoomService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/partner")
@RequiredArgsConstructor
public class PartnerRoomController {
    private final PartnerRoomService partnerRoomService;
    private final RoomRepo roomRepo;

    @PostMapping("/{hotelId}/rooms")
    public ResponseEntity<?> addRoom(@PathVariable Long hotelId, @RequestBody @Valid CreateRoomRequest request) {
        String uid = getTokenUid();
        partnerRoomService.addRome(uid, hotelId, request);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    @GetMapping("/{hotelId}/rooms")
    public ResponseEntity<List<RoomResponseDTO>> getRooms(@PathVariable Long hotelId) {
        String uid = getTokenUid();
        List<RoomResponseDTO> rooms = partnerRoomService.getRooms(uid, hotelId);
        return ResponseEntity.ok(rooms);
    }

    @PatchMapping("/{roomId}/rooms")
    public ResponseEntity<RoomResponseDTO> updateRoom(@PathVariable Long roomId, @RequestBody @Valid UpdateRoomRequest request) {
        String uid = getTokenUid();
        RoomResponseDTO roomResponseDTO = partnerRoomService.updateRoom(uid, roomId, request);
        return ResponseEntity.ok(roomResponseDTO);
    }

    @DeleteMapping("/{roomId}/rooms")
    public ResponseEntity<Void> deleteRoom(@PathVariable Long roomId) {
        String uid = getTokenUid();
        partnerRoomService.deleteRoom(uid, roomId);
        return ResponseEntity.noContent().build();
    }



    private String getTokenUid() {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        return securityContext.getAuthentication().getPrincipal().toString();
    }
}
