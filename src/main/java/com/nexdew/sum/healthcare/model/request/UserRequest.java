package com.nexdew.sum.healthcare.model.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserRequest {

    private  String  id;
    private Boolean status;
    @NotNull(message = "Mobile Number cannot be null")
    @NotBlank
    private String mobileNumber;
    @NotNull(message = "Username cannot be null")
    @NotBlank
    private String username;
    private String nextStep;
    private String organisation;


}
