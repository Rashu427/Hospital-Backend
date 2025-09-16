package com.nexdew.sum.healthcare.entity;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;


@Entity
@Table(name = "discount_authority",schema = "organisation")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiscountAuthority extends Auditable {

    @Id
    private String id ;
    @OneToOne
    private UserProfile authority;
    private String priority;
    private Boolean status;
    private Double limitPercentage;
    private Double maximumAmount;
    @ManyToOne
    @JoinColumn(name = "branch_id")
    private Branch hospital;

    @ManyToOne
    @JoinColumn(name = "organisation_id")
    private Organisation organisation;
    public  DiscountAuthority(String id)
    {
        this.id=id;
    }
}
