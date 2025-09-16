package com.nexdew.sum.healthcare.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import java.util.Date;
@Entity
@Data
@Table(name = "ipdBillDetails", schema = "organisation")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IpdBillDetails {
    @Id
    private String id;
    private String patientName;

    private String age;

    private String gender;

    private String father;
    private String husband;

    private String mobileNumber;
    private String address;

    private String consultantDoctor;

    private String patientType;

    private String aadhaarNumber;


    @OneToOne
    private   IpdDetail ipd;
    @OneToOne
    private  Patient uHid;
    @OneToOne
    private Opd opd;

    private String billNo;

    private Date billDate;

    private Date admissionDate;

    private Date dischargeDate;

    private String dischargeType;
    @OneToOne
    private ControlUnit ward;


}
