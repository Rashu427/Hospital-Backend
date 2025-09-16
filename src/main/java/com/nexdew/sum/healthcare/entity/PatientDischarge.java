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
@Table(name = "ipd_discharge", schema = "organisation")
@NoArgsConstructor
@AllArgsConstructor
public class PatientDischarge {

    @Id
    private String id;
    @OneToOne
    private IpdDetail ipdDetails;
    @OneToOne
    private Patient patient;
    @ManyToOne
    private Room room;

    private Date dischargeDate;
    private String estimatedBillAmount;
    private String dischargeMode;
    @ManyToOne
    @JoinColumn(name = "ward_control_unit_id")
    private ControlUnit ward;
    @OneToOne
    private Bed bed;

    private String paidAmount;

    private String conditionAtDischarge;

    @Column(columnDefinition = "boolean default true")
    private boolean status;


}
