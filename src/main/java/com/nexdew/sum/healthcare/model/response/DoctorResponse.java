package com.nexdew.sum.healthcare.model.response;

import com.nexdew.sum.healthcare.entity.ControlUnit;
import com.nexdew.sum.healthcare.entity.Doctor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DoctorResponse {

    private String id;

    private String name;

    private String avatar;

    private ControlUnit department;

    private ControlUnit designation;

    private String email;

    private String mobileNumber;

    private String noOfVisited;

    private Boolean isDefault;

    private Date lastModifiedDate;

    public DoctorResponse(Doctor doctor) {
        this.id = doctor.getId();
        this.avatar = doctor.getPersonalDetail().getAvatar();
        this.email = doctor.getPersonalDetail().getEmail();
        this.department = doctor.getDepartment();
        this.designation = doctor.getDesignation();
        this.name = doctor.getPersonalDetail().getFirstName();
        this.noOfVisited = doctor.getNoOfVisit();
        this.mobileNumber = doctor.getPersonalDetail().getUser().getMobileNumber();
        this.isDefault = doctor.getIsDefault();
        this.lastModifiedDate = doctor.getLastModifiedDate();
    }

}
