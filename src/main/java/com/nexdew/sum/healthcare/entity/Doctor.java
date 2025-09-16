package com.nexdew.sum.healthcare.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;

import java.io.Serializable;

@Entity
@Data
@Builder
@Table(name = "doctor_details", schema = "organisation")
@NoArgsConstructor
@AllArgsConstructor
public class Doctor extends Auditable implements Serializable {

    @Id
    @Column(name = "doctor_id")
    private String id;

    @OneToOne
    private ControlUnit department;

    @OneToOne
    private ControlUnit designation;

    @Column(name = "fee_group")
    private String feeGroup;

    @Column(name = "free_visit_days")
    private String freeVisitDays;

    @Column(name = "no_of_visit")
    private String noOfVisit;

    @Column(name = "opd_number")
    private String opdNumber;
    
    private Boolean status;

    @Column(name="opd_duration")
    private Integer opdDuration;

    @OneToOne
    @JoinColumn(name = "user_profile_id")
    private UserProfile personalDetail;

    @OneToOne
    private Branch hospital;

    @Column(name="is_default")
    private Boolean isDefault;

    public Doctor(String id){
        this.id = id;
    }
  
}
