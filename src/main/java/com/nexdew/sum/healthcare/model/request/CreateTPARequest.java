package com.nexdew.sum.healthcare.model.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateTPARequest {

    @NotNull(message = "id cannot be null")
    private String id;

    @NotNull(message = "Name cannot be null")
    @NotBlank
    private String name;
    @NotNull(message = "Agent cannot be null")
    @NotBlank
    private String agent;
    @NotNull(message = "ContactPerson cannot be null")
    @NotBlank
    private String contactPerson;
    private String address;
    @NotNull(message = "Phone number cannot be null")
    private String telephone;
    private String state;
    private String city;
    @NotNull(message = "email cannot be null")
    @Pattern(regexp = "^[a-zA-Z0-9+_.-]+@[a-zA-Z0-9.-]+$", message = "your email is not valid")
    private String email;
    private String mobile;
    private String pincode;
    private String saleTaxNo;
    private String payTermsNo;
    private double creditLimit;
    private String holdDispatchDays;
    private String dealingPerson;
    private String dealingPersonMobile;
    private String nameBank;
    private String dealOtherCompany;
    private String customerRemarks;
    private String saleExecutiveRemarks;
    private String otherRemarks;
    private String organisationId;
    private String hospitalId;
    private boolean status;
}
