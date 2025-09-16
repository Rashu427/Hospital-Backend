package com.nexdew.sum.healthcare.model.dto;


import com.nexdew.sum.healthcare.model.response.DoctorDropDownDTO;
import com.nexdew.sum.healthcare.constants.Gender;
import com.nexdew.sum.healthcare.constants.SlotBookingEnum;

import com.nexdew.sum.healthcare.entity.DoctorAppointment;

import lombok.Data;
import lombok.NoArgsConstructor;


import java.util.Date;

@Data
@NoArgsConstructor
public class DoctorAppointmentDto{
    private String id;
    private DoctorDropDownDTO doctor;
    private String appointmentNumber;
    private String salutation;
    private String firstName;
    private Date dob;
    private Gender gender;
    private String mobileNumber;
    private String appointmentInfo;
    private Date appointmentDate;
    private Boolean status;
    private Date appointmentStartTime;
    private Date appointmentEndTime;
    private String doctorSlotId;
    private String lastName;
    private String fatherOrSpouseName;
    private SlotBookingEnum appointmentStatus;

    public DoctorAppointmentDto(DoctorAppointment da){
        this.id = da.getId();
        this.doctor = new DoctorDropDownDTO();
        this.doctor.setId(da.getDoctor().getId());
        this.doctor.setName(da.getDoctor().getPersonalDetail().getFirstName());
        this.doctor.setAvatar(da.getDoctor().getPersonalDetail().getAvatar());
        this.doctor.setEmail(da.getDoctor().getPersonalDetail().getEmail());
        this.doctor.setDepartment(da.getDoctor().getDepartment());
        this.doctor.setDesignation(da.getDoctor().getDesignation());
        this.appointmentNumber = da.getAppointmentNumber();
        this.salutation = da.getSalutation();
        this.firstName = da.getPatientName();
        this.dob = da.getDob();
        this.gender = da.getGender();
        this.mobileNumber = da.getMobileNumber();
        this.appointmentInfo = da.getAppointmentInfo();
        this.appointmentDate = da.getAppointmentDate();
        this.status = da.isStatus();
        this.appointmentStartTime = da.getAppointmentStartTime();
        this.appointmentEndTime = da.getAppointmentEndTime();
        this.appointmentStatus = da.getAppointmentStatus();
        this.lastName = da.getLastName();
        this.fatherOrSpouseName = da.getFatherOrSpouseName();
        this.doctorSlotId = da.getDoctorSlot().getId();
    }

}
