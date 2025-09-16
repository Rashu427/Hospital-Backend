package com.nexdew.sum.healthcare.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity(name = "ipdDoctorVisit")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "doctor_visit",schema = "organisation")
public class IpdDoctorVisit extends Auditable implements Serializable {

    @Id
    private String id;
    @Column(name = "visit_date")
    private Date visitDate;

    private String description;

    @Column(name = "ipd_number")
    private String ipdNumber;



    @ManyToOne
    @JoinColumn(name = "visiting_doctor")
    private Doctor visitingDoctor;

    @Column(name = "ward_name")
    private String wardName;

    @Column(name = "no_of_visit")
    private Integer noOfVisit;

    @Column(name = "charges_per_visit")
    private Double chargesPerVisit;

    @Column(name = "charges_applicable")
    private Double chargesApplicable;

    @ManyToOne
    @JoinColumn(name = "patient")
    private  Patient patient;

    private  String patientName;

    @ManyToOne
    @JoinColumn(name = "ipd_detail")
    private IpdDetail ipdDetail;

    @Column(name = "is_visited")
    private Boolean isVisitedDoctor;
    @ManyToOne
    @JoinColumn(name="branch_id")
    private Branch hospital;
    private  boolean status;

    public IpdDoctorVisit(String id){
        this.id = id;
    }

}
