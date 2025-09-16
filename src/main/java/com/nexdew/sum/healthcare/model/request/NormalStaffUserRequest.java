package com.nexdew.sum.healthcare.model.request;

import com.nexdew.sum.healthcare.constants.Gender;
import com.nexdew.sum.healthcare.constants.MaritalStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NormalStaffUserRequest {

    private String id;
    private String userName;

    @NotNull(message = "First Name cannot be null")
    @NotBlank
    private String firstName;

    private String lastName;

    private String country;

    private String lang;

    @NotNull(message = "Password cannot be null")
    @NotBlank
    private String password;

    @Pattern(message="Aadhar no. should have 12 digit", regexp="^(\\s*|\\d{12})$")
    private String aadharCard;

    private String avatar;

    private Date dob;

    private String emailAddress;

    private String hospitalId;

    private String fatherOrSpouseName;

    private Gender gender;

    private String organisationId;

    @NotNull(message = "mobileNumber cannot be null")
    @NotBlank
    private String mobileNumber;

    private List<String> roleIds;

    private String salutation;

    private MaritalStatus maritalStatus;

    private String addressLine;

    private String landmark;

    private String city;

    private String zipCode;

    private String state;

}
