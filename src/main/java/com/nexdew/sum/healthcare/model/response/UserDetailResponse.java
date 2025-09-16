package com.nexdew.sum.healthcare.model.response;

import com.nexdew.sum.healthcare.model.dto.HospitalDto;
import com.nexdew.sum.healthcare.model.dto.OrganisationDto;
import com.nexdew.sum.healthcare.constants.Gender;
import com.nexdew.sum.healthcare.constants.MaritalStatus;
import com.nexdew.sum.healthcare.constants.UserType;
import lombok.*;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDetailResponse implements Serializable {
    private String id;
    private String username;
    private String email;
    private String aadharNumber;
    private Date dob;
    private String firstName;
    private String fatherOrSpouseName;
    private Gender gender;
    private HospitalDto hospital;
    private String lastName;
    private MaritalStatus maritalStatus;
    private String mobileNumber;
    private OrganisationDto organisation;
    private boolean profileCompleted;
    private UserType userType;
    private boolean status;
    private String nextStep;
    private List<String> permissions;
    private List<String> roles;
    private String userProfileId;
    private String avatar;
}
