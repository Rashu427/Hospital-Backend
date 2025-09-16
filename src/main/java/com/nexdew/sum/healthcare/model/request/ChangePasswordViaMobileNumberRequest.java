package com.nexdew.sum.healthcare.model.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class ChangePasswordViaMobileNumberRequest {

    @NotNull(message="Mobile number can not be null.")
    @NotBlank
    private String mobileNumber;

    @NotNull(message="New password can not be null")
    @NotBlank
    private String newPassword;

    @NotBlank
    @NotNull(message="Confirm password can not be null")
    private String confirmPassword;
}
