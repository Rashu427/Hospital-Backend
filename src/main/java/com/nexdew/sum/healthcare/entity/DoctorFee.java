package com.nexdew.sum.healthcare.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;

@Entity
@Data
@Builder
@Table(name = "doctor_fee", schema = "organisation")
@NoArgsConstructor
@AllArgsConstructor
public class DoctorFee extends Auditable {
    @Id
    @Column(name = "doctor_fee_id")
    private String id;

    @ManyToOne
    @JoinColumn(name = "doctor_id")
    private Doctor doctor;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private ControlUnit category;

    @ManyToOne
    @JoinColumn(name = "opd_type_id")
    private ControlUnit opdType;

    @Column(name = "fees")
    private Double fees;
}
