package com.nexdew.sum.healthcare.model.response;

import com.nexdew.sum.healthcare.entity.IpdBed;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class IpdBedHistoryResponse {

    private String ward;
    private String roomNumber;

    private String roomId;
    private String bed;
    private String ipdId;
    private String patientId;
    private Date bookDate;
    private Date exitDate;

    public  IpdBedHistoryResponse(IpdBed ipdBed)
    {
        this.ward=ipdBed.getWard().getDescription();
        this.roomNumber =ipdBed.getRoom().getRoomNumber();
        this.bed=ipdBed.getBed().getBedNumber();
        this.ipdId=ipdBed.getIpdDetail().getId();
        this.patientId=ipdBed.getPatient().getUhid();
        this.bookDate=ipdBed.getBookDate();
        this.exitDate=ipdBed.getExitDate();
        this.roomId = ipdBed.getRoom().getId();
    }
}
