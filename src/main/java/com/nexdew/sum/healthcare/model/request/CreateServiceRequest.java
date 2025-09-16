package com.nexdew.sum.healthcare.model.request;

import com.nexdew.sum.healthcare.constants.PatientServiceType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateServiceRequest {

    private String id;

    @NotBlank
    @NotNull
    private String serviceName;
    @NotNull
    private PatientServiceType serviceType;
    @Min(0)
    private double opdCharges;
    @Min(0)
    private double ipdCharges;
    private boolean chargesEditable;
    private String echsNumber;
    private String serviceCodeNumber;
    private boolean discountAvailable;
    private String departmentId;
    private boolean defaultService;
    private boolean dailyService;
    private boolean restrictedService;
    @NotNull
    @NotBlank
    private String hospitalId;
    @NotNull
    @NotBlank
    private String organisationId;
    private boolean status;
}
