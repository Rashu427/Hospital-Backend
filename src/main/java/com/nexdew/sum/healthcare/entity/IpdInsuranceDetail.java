package com.nexdew.sum.healthcare.entity;

import com.nexdew.sum.healthcare.model.dto.IpdInsuranceDetailDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Table(name = "insurance_detail", schema = "organisation")
public class IpdInsuranceDetail extends Auditable implements Serializable {

    @Id
    private String id;

    @Column(columnDefinition = "boolean default false")
    private boolean insurance;

    @Column(name = "insurance_number")
    private String insuranceNumber;
    @ManyToOne
    private TPA tpa;

    @Column(name = "tpa_number")
    private String tpaNumber;

    @Column(name = "employee_name")
    private String employeeName;

    @Column(name = "card_number")
    private String cardNumber;

    @Column(name = "basic_salary")
    private Double basicSalary;

    @Column(name = "ccna_number")
    private String authorizationOrCcnaNumber;

    @Column(name = "aadhar_number")
    private String aadharCardNumber;

    @Column(name = "pan_card")
    private String panCardNumber;

    @Column(name = "policy_number")
    private String policyNumber;

    @OneToOne
    private IpdDetail ipdDetail;

    private boolean status;

    public IpdInsuranceDetail(String id){
        this.id = id;
    }

    public IpdInsuranceDetail(IpdInsuranceDetailDto insuranceDetailDto) {
        this.id = insuranceDetailDto.getId() !=null ? insuranceDetailDto.getId() : null;
        this.insurance = insuranceDetailDto.isInsurance();
        this.insuranceNumber = insuranceDetailDto.getInsuranceNumber() !=null ? insuranceDetailDto.getInsuranceNumber() : null;
         this.tpa=  insuranceDetailDto.getTpa()!=null ? new TPA(insuranceDetailDto.getTpa()) : null;
         this.tpaNumber = insuranceDetailDto.getTpaNumber()!=null ? insuranceDetailDto.getTpaNumber() :null;
        this.employeeName = insuranceDetailDto.getEmployeeName()!=null ? insuranceDetailDto.getEmployeeName() :null;
        this.cardNumber = insuranceDetailDto.getCardNumber()!=null ?insuranceDetailDto.getCardNumber() :null;
        this.basicSalary = insuranceDetailDto.getBasicSalary() !=null? insuranceDetailDto.getBasicSalary() :null;
        this.authorizationOrCcnaNumber = insuranceDetailDto.getAuthorizationOrCcnaNumber() !=null ? insuranceDetailDto.getAuthorizationOrCcnaNumber() :null;
        this.aadharCardNumber = insuranceDetailDto.getAadharCardNumber()!=null ?insuranceDetailDto.getAadharCardNumber() :null;
        this.panCardNumber = insuranceDetailDto.getPanCardNumber()!=null ? insuranceDetailDto.getPanCardNumber() :null;
    }
}
