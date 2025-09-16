package com.nexdew.sum.healthcare.model.response;


import com.nexdew.sum.healthcare.constants.Gender;
import com.nexdew.sum.healthcare.constants.MaritalStatus;
import com.nexdew.sum.healthcare.entity.Opd;
import com.nexdew.sum.healthcare.entity.Patient;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OPDListResponse {

    private String id;
    private String userId;
    private String patientId;
    private String salutation;
    private String firstName;
    private String lastName;
    private Date dob;
    private String fatherOrSpouseName;
    private String mobileNumber;
    private DoctorDropDownDTO doctor;
    private Date expiredAt;
    private Date lastModifiedDate;
    private Date registrationDate;
    private String orderId;
    private Gender gender;
    private MaritalStatus maritalStatus;
    private String uhid;

    public OPDListResponse(Opd opd) {
        Patient patient = opd.getPatient();
        this.id = opd.getId();
        this.userId = patient.getPersonalDetails().getId();
        this.patientId = patient.getId();
        this.salutation = patient.getPersonalDetails().getSalutation();
        this.firstName = patient.getPersonalDetails().getFirstName();
        this.lastName = patient.getPersonalDetails().getLastName();
        this.dob = patient.getPersonalDetails().getDob();
        this.fatherOrSpouseName = patient.getPersonalDetails().getFatherOrSpouseName();
        this.mobileNumber = patient.getPersonalDetails().getUser().getMobileNumber();
        this.expiredAt = opd.getExpiredAt();
        this.lastModifiedDate = opd.getLastModifiedDate();
        this.registrationDate = opd.getRegistrationDateAndTime();
        this.orderId = opd.getOrderId();
        this.gender = patient.getPersonalDetails().getGender();
        this.uhid=patient.getUhid();
        this.maritalStatus = patient.getPersonalDetails().getMaritalStatus();
        if(opd.getDoctor() != null) {
            this.doctor = DoctorDropDownDTO.builder()
                            .id(opd.getDoctor().getId())
                            .department(opd.getDoctor().getDepartment())
                            .designation(opd.getDoctor().getDesignation())
                            .name(opd.getDoctor().getPersonalDetail().getFirstName() + " " + opd.getDoctor().getPersonalDetail().getLastName())
                            .avatar(opd.getDoctor().getPersonalDetail().getAvatar())
                            .build();
            }
    }


}
