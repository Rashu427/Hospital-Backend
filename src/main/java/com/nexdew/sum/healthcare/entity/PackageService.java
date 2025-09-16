package com.nexdew.sum.healthcare.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(
        name = "hospital_package_services",
        schema = "organisation",
        uniqueConstraints = @UniqueConstraint(columnNames={"package_id", "service_id", "lab_id"})
)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PackageService extends Auditable implements Serializable {

    @Id
    private String id;

    @ManyToOne
    @JoinColumn(name = "package_id")
    private Package packages;

    @ManyToOne
    @JoinColumn(name = "service_id")
    private Service service;

    @ManyToOne
    @JoinColumn(name = "lab_id")
    private LabTest lab;

    @ManyToOne
    @JoinColumn(name = "hospital_id")
    private Branch hospital;

    private boolean status;

    private double amount;
}
