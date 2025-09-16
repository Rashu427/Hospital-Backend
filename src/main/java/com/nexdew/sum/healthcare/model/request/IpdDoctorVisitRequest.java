package com.nexdew.sum.healthcare.model.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class IpdDoctorVisitRequest {

     private String id;
    @NotNull(message = "Doctor Details cannot be null")
    @NotBlank
    private String visitingDoctor;
    @NotNull(message = "No of Visits cannot be null")
    private Integer noOfVisit;
    private Double chargesPerVisit;
    private Double chargesApplicable;
    @NotNull(message = "Ipd id cannot be null")
    @NotBlank
    private String ipdId;
    private String description;
    @NotNull(message = "Hospital id cannot be null")
    @NotBlank
    private String hospitalId;




}
