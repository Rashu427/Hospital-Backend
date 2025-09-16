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
@Table(name = "lab_test", schema = "organisation")
@NoArgsConstructor
@AllArgsConstructor
public class LabTest  extends Auditable implements Serializable {

    @Id
    @Column(name = "id")
    private String id;

    @ManyToOne
    @JoinColumn(name="hospital_id")
    private Branch hospital;

    private String testName;

    private String code;

    private String testMethod;

    private String orderSequence;

    private boolean status;

    private Double mrpAmount;

    private Double splAmount;

    private Double cghsAmount;

    @ManyToOne
    @JoinColumn(name="main_group")
    private ControlUnit mainGroup;

    public  LabTest(String id)
    {
        this.id=id;
    }

}
