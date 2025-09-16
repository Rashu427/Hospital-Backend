package com.nexdew.sum.healthcare.model.response;

import com.nexdew.sum.healthcare.entity.Doctor;
import com.nexdew.sum.healthcare.entity.IpdDetail;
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
public class DoctorVisitResponse
{
    private Doctor visitingDoctor;
    private Date visitDate;
    private Integer noOfVisit;
    private Double chargesPerVisit;
    private Double chargesApplicable;

    private IpdDetail ipdDetail;
 public  DoctorVisitResponse(IpdDoctorVisit ipdDoctorVisit)
 {
     this.visitDate=ipdDoctorVisit.getVisitDate();
     this.visitingDoctor=ipdDoctorVisit.getVisitingDoctor();
     this.noOfVisit=ipdDoctorVisit.getNoOfVisit();
     this.chargesApplicable=ipdDoctorVisit.getChargesApplicable();
     this.chargesPerVisit=ipdDoctorVisit.getChargesPerVisit();
     this.ipdDetail=ipdDoctorVisit.getIpdDetail();

 }

}
