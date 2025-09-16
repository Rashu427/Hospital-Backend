package com.nexdew.sum.healthcare.entity;

import com.nexdew.sum.healthcare.constants.PatientLabMode;
import com.nexdew.sum.healthcare.constants.PatientLabStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;

@Entity
@Table(name = "patient_lab_test", schema = "organisation")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PatientLabTest extends Auditable {

    @Id
    private String id;

    @ManyToOne
    @JoinColumn(name = "lab_test_id")
    private LabTest labTest;

    @ManyToOne
    @JoinColumn(name = "patient_id")
    private Patient patient;

    @ManyToOne
    @JoinColumn(name = "opd_id")
    private Opd opd;

    @ManyToOne
    @JoinColumn(name = "ipd_detail_id")
    private IpdDetail ipdDetail;

    @Column(name = "patient_lab_mode")
    private PatientLabMode patientLabMode;

    private Double amount;

    @OneToOne
    @JoinColumn(name = "discount_authority_id")
    private DiscountAuthority discountAuthority;

    private double discount;

    @Enumerated
    @Column(name = "lab_test_status")
    private PatientLabStatus patientLabStatus;
}
