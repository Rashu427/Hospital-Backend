package com.nexdew.sum.healthcare.entity;

import com.nexdew.sum.healthcare.constants.LabItemFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;

@Entity
@Data
@Table(name = "lab_item", schema = "organisation")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LabItem extends Auditable {

    @Id
    private String id;

    @Column(name = "code")
    private String code;

    @Column(name = "name")
    private String name;

    @ManyToOne
    private ControlUnit group;

    @ManyToOne
    private ControlUnit unit;

    @ManyToOne
    @JoinColumn(name = "default_value")
    private ControlUnit defaultValue;

    @Enumerated
    private LabItemFormat format;

    @ManyToOne
    private ControlUnit method;

    @Column(name = "guidelines", columnDefinition = "TEXT")
    private String guidelines;

    @ManyToOne
    @JoinColumn(name = "hospital_id")
    private Branch hospital;

    private boolean status;

}
