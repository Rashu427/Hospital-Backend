package com.nexdew.sum.healthcare.model.dto;
import com.nexdew.sum.healthcare.entity.Branch;
import com.nexdew.sum.healthcare.entity.ControlUnit;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;





@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor

public class RoomDto {


    private String id;


    private ControlUnit ward;
    private String roomNumber;
    private double charges;

    private Branch branch;

}
