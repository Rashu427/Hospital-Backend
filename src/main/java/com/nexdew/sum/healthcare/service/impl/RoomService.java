package com.nexdew.sum.healthcare.service.impl;


import com.nexdew.sum.healthcare.model.request.RoomRequest;
import com.nexdew.sum.healthcare.model.response.BedResponse;
import com.nexdew.sum.healthcare.model.response.RoomResponse;

import java.util.List;


public interface RoomService {
    public String saveRoom(RoomRequest roomRequest);
    public List<RoomResponse> getRoomByWardId(String wardId);

    public List<BedResponse> getBedByRoomId(String roomId);

    public void deleteBed(String bedId);

    public void deleteRoom(String roomId);


    RoomRequest getById(String id);
}
