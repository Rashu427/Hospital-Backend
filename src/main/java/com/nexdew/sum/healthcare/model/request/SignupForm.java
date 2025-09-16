package com.nexdew.sum.healthcare.model.request;

import com.nexdew.sum.healthcare.constants.UserType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SignupForm {

    @NotNull(message = "firstName cannot be null")
    @NotBlank
    private String firstName;

    private String lastName;

    @NotNull(message ="Password cannot be null" )
    @NotBlank
    private String password;

    @NotNull(message ="UserType cannot be null" )
    private UserType userType;

    private String email;

    @NotNull(message ="Mobile number can not be null" )
    @NotBlank(message ="Mobile number can not be blank")
    @Pattern(regexp = "(0/91)?[6-9]\\d{9}")
    private String mobileNumber;

}
