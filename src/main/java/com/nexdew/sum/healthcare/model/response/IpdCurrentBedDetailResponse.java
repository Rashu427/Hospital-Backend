package com.nexdew.sum.healthcare.model.response;

import com.nexdew.sum.healthcare.entity.IpdBed;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class IpdCurrentBedDetailResponse {

    private  String patientName;
    private  String wardDetails;
    private String roomDetails;
    private String bedDetails;
    private String ipdId;
    private String uhid;

    public  IpdCurrentBedDetailResponse(IpdBed ipdBed)
    {
        this.patientName=ipdBed.getPatient().getPersonalDetails().getFirstName();
        this.wardDetails=ipdBed.getWard().getDescription();
        this.roomDetails=ipdBed.getRoom().getRoomNumber();
        this.bedDetails=ipdBed.getBed().getBedNumber();
        this.ipdId=ipdBed.getIpdDetail().getId();
        this.uhid=ipdBed.getPatient().getUhid();
    }

}
