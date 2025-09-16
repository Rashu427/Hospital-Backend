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
@Table(name="TPA",schema = "organisation")
@AllArgsConstructor
@NoArgsConstructor
public class TPA  extends  Auditable implements Serializable {

    @Id
    private String id;
    private String name;
    @OneToOne
    @JoinColumn(name = "agent")
    private ControlUnit agent;

    private String contactPerson;
    private String address;
    private String telephone;
    private String state;
    private String city;
    private String email;
    private String mobile;
    private String pincode;
    private String saleTaxNo;
    private String payTermsNo;
    private double creditLimit;
    private String holdDispatchDays;
    private String dealingPerson;
    private String dealingPersonMobile;
    private String nameBank;
    private String dealOtherCompany;
    private String customerRemarks;
    private String saleExecutiveRemarks;
    private String otherRemarks;
    private boolean status;

    @ManyToOne
    @JoinColumn(name="branch_id")
    private Branch hospital;

    public TPA(String id)
    {
        this.id=id;
    }


}
