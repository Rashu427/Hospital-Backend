package com.nexdew.sum.healthcare.model.request;

import com.nexdew.sum.healthcare.constants.Gender;
import com.nexdew.sum.healthcare.constants.MaritalStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDetailRequestDTO {

    @NotNull(message = "User Profile Id is required.")
    private String id;

    private String aadharNumber;

    private String email;

    @NotNull(message = "Mobile number is required.")
    private String mobileNumber;

    @NotNull(message = "FirstName is required.")
    private String firstName;

    private String lastName;

    private String salutation;

    private Date dob;

    private Gender gender;

    private MaritalStatus maritalStatus;

    private String fatherOrSpouseName;

    private String avatar;

}
