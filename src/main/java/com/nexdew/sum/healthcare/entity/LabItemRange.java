package com.nexdew.sum.healthcare.entity;

import com.nexdew.sum.healthcare.constants.LabItemRangePatientType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;

@Entity
@Data
@Table(name = "lab_item_range", schema = "organisation")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LabItemRange extends Auditable {

    @Id
    private String id;

    @Column(name = "patient_type")
    @Enumerated
    private LabItemRangePatientType patientType;

    private Integer ageFrom;

    private Integer ageTo;

    private Double rangeFrom;

    private Double rangeTo;

    @ManyToOne
    @JoinColumn(name = "lab_item_id")
    private LabItem labItem;

    private boolean status;
}
