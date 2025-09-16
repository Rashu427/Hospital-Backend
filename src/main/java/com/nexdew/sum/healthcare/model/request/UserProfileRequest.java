package com.nexdew.sum.healthcare.model.request;

import com.nexdew.sum.healthcare.constants.Gender;
import com.nexdew.sum.healthcare.constants.MaritalStatus;
import com.nexdew.sum.healthcare.constants.UserType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Column;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileRequest {

    private String id;
    private String aadharNumber;
    private String email;
    private UserType userType;
    private String salutation;
    private Date dob;
    private Gender gender;
    private MaritalStatus maritalStatus;
    private String fatherOrSpouseName;
    private String categoryId;
    private String firstName;
    private String avatar;
    private String lastName;

}
