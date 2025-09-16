package com.nexdew.sum.healthcare.model.request;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VerifyOtpRequest {

    @NotNull
    @NotBlank
    @Size(min = 10, max = 10, message = "Mobile no. should have 10 digit.")
    private String mobileNumber;

    @NotNull
    @NotBlank
    private String otp;
}
