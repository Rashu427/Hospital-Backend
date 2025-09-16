package com.nexdew.sum.healthcare.model.request;


import com.nexdew.sum.healthcare.constants.Gender;
import com.nexdew.sum.healthcare.constants.MaritalStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientUpdateRequest {

    @NotNull(message = "Please provide the first name.")
    @NotBlank(message = "Please provide the first name.")
    private String firstName;

    private String avatar;

    @NotNull(message = "Please provide the last name.")
    @NotBlank(message = "Please provide the last name.")
    private String lastName;

    private String aadharNumber;

    private String email;

    @NotNull(message = "Please provide the salutation.")
    @NotBlank(message = "Please provide the salutation.")
    private String salutation;

    @NotNull(message = "Please provide the date of birth.")
    private Date dob;

    @NotNull(message = "Please provide the gender.")
    @NotBlank(message = "Please provide the gender.")
    private Gender gender;

    private MaritalStatus maritalStatus;

    @NotNull(message = "Please provide the gender.")
    @NotBlank(message = "Please provide the gender.")
    private String fatherOrSpouseName;

    private String categoryId;

    private List<String> preExistingDisease;
}
