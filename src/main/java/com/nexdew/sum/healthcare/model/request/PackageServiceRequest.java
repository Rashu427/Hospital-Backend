package com.nexdew.sum.healthcare.model.request;

import com.nexdew.sum.healthcare.constants.ServicesTypes;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class PackageServiceRequest {

    private String id;

    @NotNull
    @NotBlank
    private String serviceId;

    @NotNull
    @NotBlank
    private ServicesTypes serviceType;

    @NotNull
    private double amount;
}
