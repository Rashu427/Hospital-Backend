package com.nexdew.sum.healthcare.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

@Entity
@Data
@Builder
@Table(name = "ipd_against_bill_receipt", schema = "organisation")
@NoArgsConstructor
@AllArgsConstructor
public class IpdAgainstBillReceipt {
    @Id
    private String id;
    @Column(name="receipt_no")
    private String receiptNo;


    @OneToOne
    private Patient uhidId;

    private String address;

    @OneToOne
    private ControlUnit category;
    @Column(name="receipt_mode")
    private String receiptMode;
    @Column(name="patient_name")
    private String patientName;

    private Date date;
    @OneToOne
    private IpdDetail ipDetail;

    private String age;

    private String gender;

    private String amount;



}
