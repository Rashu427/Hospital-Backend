package com.nexdew.sum.healthcare.model.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class PatientByMobileNumberRequest {

    @NotNull
    @NotBlank
    private String hospitalId;

    @NotNull
    @NotBlank
    private String mobileNumber;
}
