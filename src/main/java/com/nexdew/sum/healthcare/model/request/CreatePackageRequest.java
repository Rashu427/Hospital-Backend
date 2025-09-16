package com.nexdew.sum.healthcare.model.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class CreatePackageRequest {

    private String id;

    @NotNull
    @NotBlank
    private String name;

    @NotNull
    @NotBlank
    private String hospitalId;

    private boolean chargesEditable;

    private boolean discountAvailable;

    @NotNull
    @NotBlank
    private double amount;

    @NotNull
    private List<PackageServiceRequest> services;
}