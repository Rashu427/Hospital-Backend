package com.nexdew.sum.healthcare.model.request;

import com.nexdew.sum.healthcare.constants.Gender;
import com.nexdew.sum.healthcare.constants.MaritalStatus;
import com.nexdew.sum.healthcare.constants.Message;
import com.nexdew.sum.healthcare.entity.Patient;
import com.nexdew.sum.healthcare.entity.UserProfile;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CreatePersonalDetailRequest {


    private String id;
    private String aadharCard;
    @NotNull(message ="Invalid Patient Name")
    @NotBlank(message = "Invalid Patient Name")
    private String firstName;
    private String lastName;
    private Date dob;
    private String email;
    @NotNull(message = "Please provide the gender")
    @NotBlank(message = "Please provide the gender")
    private Gender gender;
    private MaritalStatus maritalStatus;
    private String fatherOrSpouseName;
    private String salutation;

    @NotNull(message = "Please provide a mobile number.")
    @NotBlank(message = "Please provide a mobile number.")
    private String mobileNumber;

    @NotNull(message = "Please provide a category for patient.")
    @NotBlank(message = "Please provide a category for patient.")
    private String categoryId;
    private String avatar;
    private String userProfileId;
    private String uhid;
    private List<String> preExistingDisease;

    public  CreatePersonalDetailRequest(Patient patient)
    {
        this.id = patient.getId();
        this.uhid = patient.getUhid();
        UserProfile userProfile = patient.getPersonalDetails();
        this.userProfileId=userProfile.getId();
        this.firstName=userProfile.getFirstName();
        this.lastName=userProfile.getLastName();
        this.aadharCard=userProfile.getAadharNumber();
        this.dob=userProfile.getDob();
        this.email=userProfile.getEmail();
        this.gender=userProfile.getGender();
        this.maritalStatus=userProfile.getMaritalStatus();
        this.fatherOrSpouseName=userProfile.getFatherOrSpouseName();
        this.salutation=userProfile.getSalutation();
        this.mobileNumber=userProfile.getUser().getMobileNumber();
        this.categoryId=userProfile.getCategory().getId();
        this.avatar=userProfile.getAvatar();
    }
}
