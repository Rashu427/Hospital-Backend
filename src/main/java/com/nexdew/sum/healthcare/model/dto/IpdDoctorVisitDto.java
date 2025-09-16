package com.nexdew.sum.healthcare.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class IpdDoctorVisitDto {
    private String id;

    private Date visitDate;

    private String description;

    private String ipdNumber;

    private String patientName;

    private String visitingDoctor;

    private String wardName;

    private Integer noOfVisit;

    private Double chargesPerVisit;

    private Double chargesApplicable;

    private String  ipdDetail;

    private Boolean isVisitedDoctor;

}
