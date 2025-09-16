package com.nexdew.sum.healthcare.model.response;

import com.nexdew.sum.healthcare.entity.ControlUnit;
import com.nexdew.sum.healthcare.entity.Patient;

import com.nexdew.sum.healthcare.util.HealthCareUtils;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.util.ObjectUtils;

import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PatientResponse {

    private String id;

    private String firstName;

    private String avatar;

    private String lastName;

    private String aadharNumber;

    private String email;

    private String salutation;

    private Date dob;

    private String gender;

    private String maritalStatus;

    private String fatherOrSpouseName;

    private String mobileNumber;

    private String qrCode;

    private String uhid;

    private String userProfileId;

    private ControlUnit category;

    private List<String> preExistingDisease;

    private AddressResponseDTO address;

    private Date lastModifiedDate;

    public PatientResponse(Patient p) {
        this.id = p.getId();
        this.firstName = p.getPersonalDetails().getFirstName();
        this.lastName = p.getPersonalDetails().getLastName();
        this.aadharNumber = p.getPersonalDetails().getAadharNumber();
        this.email = p.getPersonalDetails().getEmail();
        this.salutation = p.getPersonalDetails().getSalutation();
        this.dob = p.getPersonalDetails().getDob();
        this.gender = p.getPersonalDetails().getGender().toString();
        this.maritalStatus = p.getPersonalDetails().getMaritalStatus().toString();
        this.fatherOrSpouseName = p.getPersonalDetails().getFatherOrSpouseName();
        this.mobileNumber = p.getPersonalDetails().getUser().getMobileNumber();
        this.userProfileId = p.getPersonalDetails().getId();
        this.uhid = p.getUhid();
        this.qrCode = HealthCareUtils.getQrCode(p, 150, 150);
        this.category = p.getPersonalDetails().getCategory();
        this.lastModifiedDate = p.getLastModifiedDate();

    }

}
