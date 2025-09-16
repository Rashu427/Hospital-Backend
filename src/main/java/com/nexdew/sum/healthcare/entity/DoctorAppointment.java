package com.nexdew.sum.healthcare.entity;

import com.nexdew.sum.healthcare.constants.Gender;
import com.nexdew.sum.healthcare.constants.SlotBookingEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

@Entity
@Data
@Builder
@Table(name = "doctor_appointment", schema = "organisation")
@NoArgsConstructor
@AllArgsConstructor
public class DoctorAppointment extends Auditable {

    @Id
    @Column(name = "id")
    private String id;

    @ManyToOne
    @JoinColumn(name = "doctor_id")
    private Doctor doctor;

    private String appointmentNumber;

    private String salutation;

    private String patientName;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "father_spouse_name")
    private String fatherOrSpouseName;

    private Date dob;

    private Gender gender;

    private String mobileNumber;

    private String appointmentInfo;

    private Date appointmentDate;

    private boolean status;

    @ManyToOne
    @JoinColumn(name = "doctor_slot")
    private DoctorSlot doctorSlot;

    private Date appointmentStartTime;

    private Date appointmentEndTime;

    @ManyToOne
    @JoinColumn(name="hospital_id")
    private Branch hospital;

    private SlotBookingEnum appointmentStatus;


}
