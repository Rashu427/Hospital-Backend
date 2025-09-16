package com.nexdew.sum.healthcare.model.response;

import com.nexdew.sum.healthcare.entity.IpdDoctorVisit;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class IpdDoctorVisitResponse {

    private Date visitDate;
    private  String visitingDoctor;
    private double noOfVisit;
    private  double chargesApplicable;
    private double chargesPerVisit;
    private  String patientName;

    public IpdDoctorVisitResponse(IpdDoctorVisit ipdDoctorVisit) {
        this.visitDate = ipdDoctorVisit.getVisitDate();
        this.visitingDoctor = ipdDoctorVisit.getVisitingDoctor().getPersonalDetail().getFirstName();
        this.noOfVisit = ipdDoctorVisit.getNoOfVisit();
        this.chargesApplicable = ipdDoctorVisit.getChargesApplicable();
        this.chargesPerVisit = ipdDoctorVisit.getChargesPerVisit();
        this.patientName = ipdDoctorVisit.getIpdDetail().getPatient().getPersonalDetails().getFirstName();
    }
}
