package com.nexdew.sum.healthcare.entity;

import com.nexdew.sum.healthcare.constants.PatientDiseaseStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

import javax.persistence.*;


@Entity
@Table(name = "patient_disease", schema = "organisation")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PatientDisease extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @ManyToOne
    private Patient patient;

    @ManyToOne
    private ControlUnit controlUnit;

    @Column(name = "patient_disease_status")
    @Enumerated(EnumType.STRING)
    private PatientDiseaseStatus patientDiseaseStatus;

    private boolean status;
}
