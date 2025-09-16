package com.nexdew.sum.healthcare.controller;


import com.nexdew.sum.healthcare.model.request.RoomRequest;

import com.nexdew.sum.healthcare.model.response.BedResponse;
import com.nexdew.sum.healthcare.model.response.RoomResponse;
import com.nexdew.sum.healthcare.service.impl.RoomService;
import com.nexdew.sum.healthcare.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;


@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping(value = "/room")
public class RoomController {

    private final RoomService roomService;

    @PostMapping(value = "/create")
    public ResponseEntity<ApiResponse> createRoom(@RequestBody @Valid RoomRequest roomRequest,
                                                  BindingResult result) {
        String roomId = roomService.saveRoom(roomRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.CREATED, "room created", roomId), HttpStatus.CREATED);
    }

    @GetMapping("/getRoomByWardId/{wardId}")
    public ResponseEntity<ApiResponse> findRoomByWardId(@PathVariable(value = "wardId") String wardId) {
        List<RoomResponse> room = roomService.getRoomByWardId(wardId);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "Fetch room by ward id", room), HttpStatus.OK);
    }

    @GetMapping("/getBedByRoomId/{roomId}")
    public ResponseEntity<ApiResponse> getBedByRoomId(@PathVariable(value = "roomId") String roomId) {
        List<BedResponse> bed = roomService.getBedByRoomId(roomId);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "Fetch room by ward id", bed), HttpStatus.OK);
    }

    @DeleteMapping("/deleteBedByBedId/{bedId}")
    public ResponseEntity<ApiResponse> deleteBedByBedId(@PathVariable(value = "bedId") String bedId) {
        roomService.deleteBed(bedId);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "bed deleted by Id", bedId), HttpStatus.OK);
    }

    @DeleteMapping("/deleteRoomByRoomId/{roomId}")
    public ResponseEntity<ApiResponse> deleteRoomByRoomId(@PathVariable(value = "roomId") String roomId) {

        roomService.deleteRoom(roomId);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "room deleted by Id", roomId), HttpStatus.OK);
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<ApiResponse> getById(@PathVariable(value = "id") String id) {
        log.info("get Room by, " + id);
        return  new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "Room fetched By id.", roomService.getById(id)), HttpStatus.OK);
    }

}

