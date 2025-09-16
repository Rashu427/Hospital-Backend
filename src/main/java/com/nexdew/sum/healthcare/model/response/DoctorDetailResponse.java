package com.nexdew.sum.healthcare.model.response;

import com.nexdew.sum.healthcare.entity.Address;
import com.nexdew.sum.healthcare.entity.ControlUnit;
import com.nexdew.sum.healthcare.entity.Doctor;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DoctorDetailResponse implements Serializable {
    private String id;
    private String firstName;
    private String lastName;
    private String email;
    private String fatherOrSpouseName;
    private String mobileNumber;
    private String gender;
    private String maritalStatus;
    private String aadharNumber;
    private AddressResponseDTO address;
    private String opdRoomNumber;
    private String freeVisitDays;
    private ControlUnit department;
    private ControlUnit designation;
    private String noOfVisited;
    private String feeGroup;
    private Integer opdDuration;
    private Date dob;

    public DoctorDetailResponse(Doctor doctor, Address address) {
        if(address != null) {
            this.address = new AddressResponseDTO(address);
        }
        this.id = doctor.getId();
        this.designation = doctor.getDesignation();
        this.department = doctor.getDepartment();
        this.firstName = doctor.getPersonalDetail().getFirstName();
        this.email = doctor.getPersonalDetail().getEmail();
        this.lastName = doctor.getPersonalDetail().getLastName();
        this.fatherOrSpouseName = doctor.getPersonalDetail().getFatherOrSpouseName();
        this.mobileNumber = doctor.getPersonalDetail().getUser().getMobileNumber();
        this.gender = doctor.getPersonalDetail().getGender().toString();
        this.aadharNumber = doctor.getPersonalDetail().getAadharNumber();
        this.opdRoomNumber = doctor.getOpdNumber();
        this.freeVisitDays = doctor.getFreeVisitDays();
        this.noOfVisited = doctor.getNoOfVisit();
        this.feeGroup = doctor.getFeeGroup();
        this.opdDuration = doctor.getOpdDuration();
        this.dob=doctor.getPersonalDetail().getDob();

    }


}
