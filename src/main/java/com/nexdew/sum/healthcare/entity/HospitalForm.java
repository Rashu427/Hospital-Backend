package com.nexdew.sum.healthcare.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Type;

import javax.persistence.*;

import static javax.persistence.FetchType.LAZY;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "hospital_form", schema = "organisation")
public class HospitalForm extends Auditable {

    @Id
    private String id;
    private String formType;
    @Lob
    @Basic(fetch = LAZY)
    @Type(type = "org.hibernate.type.TextType")
    private String description1;

    @ManyToOne
    @JoinColumn(name = "branch_id")
    private Branch hospital;

    @Column(columnDefinition = "boolean default true")
    private boolean status;


}
