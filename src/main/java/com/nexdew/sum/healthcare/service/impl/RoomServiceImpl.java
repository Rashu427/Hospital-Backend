package com.nexdew.sum.healthcare.service.impl;

import com.nexdew.sum.healthcare.constants.BedStatus;
import com.nexdew.sum.healthcare.constants.Message;
import com.nexdew.sum.healthcare.entity.*;

import com.nexdew.sum.healthcare.exception.ResourceNotFoundExeception;
import com.nexdew.sum.healthcare.model.request.BedRequest;
import com.nexdew.sum.healthcare.model.request.RoomRequest;
import com.nexdew.sum.healthcare.model.response.BedResponse;
import com.nexdew.sum.healthcare.model.response.RoomResponse;
import com.nexdew.sum.healthcare.repository.BedRepository;
import com.nexdew.sum.healthcare.repository.BranchRepository;
import com.nexdew.sum.healthcare.repository.ControlUnitRepository;

import com.nexdew.sum.healthcare.repository.RoomRepository;
import com.nexdew.sum.healthcare.util.HealthCareUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Component
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;


    private final ControlUnitRepository controlUnitRepository;

    private final BranchRepository branchRepository;

    private final BedRepository bedRepository;


    @Override
    @Transactional
    public String saveRoom(RoomRequest roomRequest) {
        String uniqueRoomId = HealthCareUtils.createUniqueId(roomRequest.getRoomNumber() + new Date() + UUID.randomUUID());
        List<BedRequest> bedReq = roomRequest.getBeds();
        Branch branch = branchRepository.findById(roomRequest.getHospitalId()).orElseThrow(() -> new ResourceNotFoundExeception(Message.NO_HOSPITAL_EXIST));
        ControlUnit ward = controlUnitRepository.findById(roomRequest.getWardId()).orElseThrow(() -> new ResourceNotFoundExeception(Message.WARD_NOT_EXIST));
        if (roomRepository.existsByWardIdAndRoomNumber(roomRequest.getWardId(), roomRequest.getRoomNumber())) {
            log.error("Room number already exists for this ward");
            throw new ResourceNotFoundExeception(Message.ROOM_ALREADY_EXIST);
        }
        log.info("Hospital , ward and room number are valid. Saving room now");
        Room room = Room.builder()
                .id(uniqueRoomId)
                .ward(ward)
                .roomNumber(roomRequest.getRoomNumber())
                .charges(roomRequest.getCharge())
                .status(true)
                .branch(branch).build();

        room = roomRepository.save(room);
        for (BedRequest br : bedReq) {
            String uniqueBedId = HealthCareUtils.createUniqueId(br.getBedNumber() + new Date() + UUID.randomUUID());
            Bed bed = Bed.builder()
                    .id(uniqueBedId)
                    .bedNumber(br.getBedNumber())
                    .room(room)
                    .bedStatus(BedStatus.AVAILABLE)
                    .status(true).build();
            if (bedRepository.existsByRoomIdAndBedNumber(uniqueRoomId, br.getBedNumber())) {
                throw new ResourceNotFoundExeception(Message.BED_ALREADY_EXIST);
            }
            bedRepository.save(bed);
        }

        log.info("Saved room and its bed");
        return room.getId();
    }

    @Override
    public List<RoomResponse> getRoomByWardId(String wardId) {
        if (!controlUnitRepository.existsById(wardId)) {
            throw new ResourceNotFoundExeception(Message.WARD_NOT_EXIST);
        }
        return roomRepository.findRoomByWardIdAndStatusTrue(wardId);
    }

    public List<BedResponse> getBedByRoomId(String roomId) {
        if (!roomRepository.existsById(roomId)) {
            throw new ResourceNotFoundExeception(Message.ROOM_NOT_EXISTS);
        }
        return bedRepository.findBedByRoomIdAndStatusTrue(roomId);
    }

    @Override
    @Transactional
    public void deleteBed(String bedId) {
        if (!bedRepository.existsByIdAndBedStatus(bedId,BedStatus.AVAILABLE)) {
            throw new ResourceNotFoundExeception(Message.OCCUPIED);
        }
        bedRepository.deleteBedByBedId(bedId);

    }

    @Override
    @Transactional
    public void deleteRoom(String roomId) {
        if(!roomRepository.existsById(roomId)){
            throw new ResourceNotFoundExeception(Message.ROOM_NOT_EXISTS);
        }
        roomRepository.deleteRoomByRoomId(roomId);

    }

    @Override
    public RoomRequest getById(String id) {
        Room room = roomRepository.findByIdAndStatus(id, true);
        if(room == null) {
            throw new ResourceNotFoundExeception("No  room exist with this id.");
        }
        List<BedRequest> beds = bedRepository.findBedByRoomIdAndStatusTrue(room.getId()).stream().map(bedResponse -> {
            return BedRequest.builder()
                    .id(bedResponse.getId())
                    .bedStatus(bedResponse.getBedStatus())
                    .bedNumber(bedResponse.getBedNumber())
                    .status(Boolean.TRUE)
                    .build();
        }).collect(Collectors.toList());
        return  RoomRequest.builder()
                .id(room.getId())
                .hospitalId(room.getBranch().getId())
                .roomNumber(room.getRoomNumber())
                .charge(room.getCharges())
                .wardId(room.getWard().getId())
                .beds(beds)
                .build();
    }


}





