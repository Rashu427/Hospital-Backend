package com.nexdew.sum.healthcare.model.response;

import com.nexdew.sum.healthcare.constants.IpdStatus;
import com.nexdew.sum.healthcare.entity.IpdBed;
import com.nexdew.sum.healthcare.entity.IpdDetail;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.util.ObjectUtils;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class IpdDetailResponse {

    private PatientResponse patientName;
    private String ipdId;
    private String wardDetails;
    private String uhidNo;
    private String bedNumber;
    private String mobileNumber;
    private String ipdNumber;
    private String roomDetails;
    private Date createdDate;
    private String doctorId;
    private  String doctorName;
    private String bedDetails;
    private Double advanceAmount;
    private IpdStatus ipdStatus;
    private Date regDateTime;

    public IpdDetailResponse(IpdDetail ipdDetail) {

        this.ipdId = ipdDetail.getId();
        this.uhidNo = ipdDetail.getPatient().getUhid();
        this.patientName = new PatientResponse(ipdDetail.getPatient());
        this.mobileNumber=ipdDetail.getPatient().getPersonalDetails().getUser().getMobileNumber();
        this.ipdNumber=ipdDetail.getIpdNumber();
        this.bedDetails=ipdDetail.getBedDetails();
        this.createdDate=ipdDetail.getCreatedDate();
        this.doctorId=ipdDetail.getDoctor().getId();
        this.doctorName=ipdDetail.getDoctor().getPersonalDetail().getFirstName();
        this.advanceAmount=ipdDetail.getAdvanceAmount();
        this.ipdStatus = ipdDetail.getIpdStatus();
        this.regDateTime = ipdDetail.getRegDateTime();
    }
}
