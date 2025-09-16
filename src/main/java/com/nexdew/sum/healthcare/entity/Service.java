package com.nexdew.sum.healthcare.entity;

import com.nexdew.sum.healthcare.constants.PatientServiceType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;

@Entity
@Data
@Table(name="service_master",schema="organisation")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Service extends Auditable {

    @Id
    @Column(name="id")
    private String id;

    private String serviceName;

    @Column(name = "service_type")
    @Enumerated(EnumType.STRING)
    private PatientServiceType serviceType;

    private double opdCharges;

    private double ipdCharges;

    private boolean chargesEditable;

    private String echsNumber;

    private String serviceCodeNumber;

    private boolean discountAvailable;

    private String departmentId;

    private boolean defaultService;

    private boolean dailyService;

    private boolean restrictedService;

    private boolean status;

    @ManyToOne
    @JoinColumn(name = "branch_id")
    private Branch hospital;

    @ManyToOne
    @JoinColumn(name = "organisation_id")
    private Organisation organisation;

    public Service(String id){
        this.id = id;
    }

}
