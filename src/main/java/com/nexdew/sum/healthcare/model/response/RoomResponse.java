package com.nexdew.sum.healthcare.model.response;

import com.nexdew.sum.healthcare.entity.Room;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RoomResponse {

    private String id;
    private double charge;
    private String roomNumber;

    public RoomResponse (Room room)
    {
        this.id=room.getId();
        this.charge=room.getCharges();
        this.roomNumber=room.getRoomNumber();
    }


}
