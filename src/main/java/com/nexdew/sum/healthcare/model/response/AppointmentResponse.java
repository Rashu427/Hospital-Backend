package com.nexdew.sum.healthcare.model.response;

import com.nexdew.sum.healthcare.constants.Gender;
import com.nexdew.sum.healthcare.constants.SlotBookingEnum;
import com.nexdew.sum.healthcare.entity.DoctorAppointment;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
public class AppointmentResponse {

    private String id;

    private String doctorName;

    private String doctorId;

    private String salutation;

    private String appointmentNumber;

    private String patientName;

    private Date dob;

    private Gender gender;

    private String mobileNumber;

    private String appointmentInfo;

    private Date appointmentDate;

    private Date appointmentStartTime;

    private Date appointmentEndTime;

    private SlotBookingEnum appointmentStatus;

    private Date lastModifiedDate;


    public AppointmentResponse(DoctorAppointment da){
        this.id=da.getId();
        this.appointmentDate=da.getAppointmentDate();
        this.appointmentStartTime=da.getAppointmentStartTime();
        this.appointmentNumber=da.getAppointmentNumber();
        this.appointmentInfo=da.getAppointmentInfo();
        this.dob=da.getDob();
        if(da.getDoctor()!=null){
            this.doctorId=da.getDoctor().getId();
            this.doctorName=da.getDoctor().getPersonalDetail().getFirstName();
        }
        this.gender=da.getGender();
        this.mobileNumber=da.getMobileNumber();
        this.patientName=da.getPatientName();
        this.salutation=da.getSalutation();
        this.appointmentEndTime = da.getAppointmentEndTime();
        this.appointmentStatus = da.getAppointmentStatus();
        this.lastModifiedDate = da.getLastModifiedDate();
    }



}
