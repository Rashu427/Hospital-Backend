package com.nexdew.sum.healthcare.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "hospital_packages",schema = "organisation")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Package extends Auditable implements Serializable {

    @Id
    private String id;

    private String name;

    @ManyToOne
    @JoinColumn(name = "hospital_id")
    private Branch hospital;

    @Column(name = "charges_editable")
    private boolean chargesEditable;

    @Column(name = "discount_available")
    private boolean discountAvailable;

    private double amount;

    private boolean status;
}
