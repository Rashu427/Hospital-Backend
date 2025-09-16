package com.nexdew.sum.healthcare.model.response;

import com.nexdew.sum.healthcare.entity.IpdDetail;
import com.nexdew.sum.healthcare.model.dto.IpdBedDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.security.PrivateKey;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class IpdPageResponse {

    private String patientName;
    private String ipdId;
    private String wardDetails;
    private String uhidNo;
    private String ipdNo;
    private boolean isMlc;
    private boolean status;
    private String doctor;
    private String mode;
    private String patientId;
    private String mobileNumber;
    private Date regDate;
    IpdBedDto ipdBedDto;


    public IpdPageResponse(IpdDetail ipdDetail) {
        this.ipdId = ipdDetail.getId();
        this.wardDetails = ipdDetail.getBedDetails();
        this.uhidNo = ipdDetail.getPatient().getUhid();
        this.patientName = ipdDetail.getPatient().getPersonalDetails().getFirstName();
        this.ipdNo = ipdDetail.getIpdNumber();
        this.isMlc = ipdDetail.isMlc();
        this.doctor = ipdDetail.getDoctor().getPersonalDetail().getFirstName();
        this.status = ipdDetail.isStatus();
        this.mode = ipdDetail.getMode().toString();
        this.patientId = ipdDetail.getPatient().getId();
        this.mobileNumber = ipdDetail.getPatient().getPersonalDetails().getUser().getMobileNumber();
        this.regDate = ipdDetail.getCreatedDate();
    }
}
