package com.nexdew.sum.healthcare.model.dto;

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
public class IpdBedDto {

    private String id;
    private Date bookDate;
    private Date exitDate;
    private Double dayCharge;
    private String bedId;
    private String bedNumber;
    private String ipdDetailId;
    private String hospitalId;
    private String organisationId;
    private String wardId;
    private String roomId;
    private String patientId;
    private String wardName;
    private String roomNumber;

    public  IpdBedDto(IpdBed ipdBed)
    {
        this.id=ipdBed.getId() !=null ? ipdBed.getId() :null;
        this.bookDate=ipdBed.getBookDate() !=null ? ipdBed.getBookDate() :null;
        this.exitDate=ipdBed.getExitDate() !=null ? ipdBed.getExitDate() :null;
        this.dayCharge=ipdBed.getDayCharge() !=null ? ipdBed.getDayCharge() :null;
        this.bedId=ipdBed.getBed().getId() !=null ? ipdBed.getBed().getId() :null;
        this.bedNumber=ipdBed.getBed().getBedNumber() !=null ? ipdBed.getBed().getBedNumber() :null;
        this.ipdDetailId=ipdBed.getIpdDetail().getId() !=null ? ipdBed.getIpdDetail().getId() :null;
        this.hospitalId=ipdBed.getHospital() !=null ? ipdBed.getHospital().getId() :null;
        this.organisationId=ipdBed.getOrganisation().getId() !=null ? ipdBed.getOrganisation().getId() :null;
        this.wardId=ipdBed.getWard().getId() !=null ? ipdBed.getWard().getId() :null;
        this.roomId=ipdBed.getRoom().getId() !=null ? ipdBed.getRoom().getId() :null;
        this.patientId=ipdBed.getIpdDetail().getPatient().getId() !=null ? ipdBed.getIpdDetail().getPatient().getId() :null;
        this.wardName = ipdBed.getWard().getValue();
        this.roomNumber = ipdBed.getRoom().getRoomNumber();
    }

}
