package com.nexdew.sum.healthcare.model.dto;

import com.nexdew.sum.healthcare.entity.IpdDetail;
import com.nexdew.sum.healthcare.entity.IpdInsuranceDetail;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class IpdInsuranceDetailDto {

    private String id;

    private boolean insurance;

    private String insuranceNumber;

    private String tpa;
    private String tpaName;

    private String tpaNumber;

    private String employeeName;

    private String cardNumber;

    private Double basicSalary;

    private String authorizationOrCcnaNumber;

    private String aadharCardNumber;
    private String policyNumber;
    private String panCardNumber;
    private IpdDetail ipdDetail;

    public  IpdInsuranceDetailDto(IpdInsuranceDetail ipdInsuranceDetail) {
        if(ipdInsuranceDetail == null || !ipdInsuranceDetail.isInsurance()) return;

        this.id=ipdInsuranceDetail.getId() != null ? ipdInsuranceDetail.getId() : null;
        this.insurance = ipdInsuranceDetail.isInsurance();
        this.insuranceNumber = ipdInsuranceDetail.getInsuranceNumber() !=null ? ipdInsuranceDetail.getInsuranceNumber() : null;
        this.tpaNumber = ipdInsuranceDetail.getTpaNumber() !=null ? ipdInsuranceDetail.getTpaNumber() : null;
        this.employeeName = ipdInsuranceDetail.getEmployeeName() !=null ? ipdInsuranceDetail.getEmployeeName() : null;
        this.cardNumber = ipdInsuranceDetail.getCardNumber() !=null ? ipdInsuranceDetail.getCardNumber() : null;
        this.basicSalary = ipdInsuranceDetail.getBasicSalary() !=null ? ipdInsuranceDetail.getBasicSalary() : null;
        this.authorizationOrCcnaNumber = ipdInsuranceDetail.getAuthorizationOrCcnaNumber() != null ? ipdInsuranceDetail.getAuthorizationOrCcnaNumber() : null;
        this.aadharCardNumber = ipdInsuranceDetail.getAadharCardNumber() != null ? ipdInsuranceDetail.getAadharCardNumber() : null;
        this.panCardNumber = ipdInsuranceDetail.getPanCardNumber() != null ? ipdInsuranceDetail.getPanCardNumber() : null;
        this.policyNumber = ipdInsuranceDetail.getPolicyNumber();
        this.tpa=ipdInsuranceDetail.getTpa() !=null ?ipdInsuranceDetail.getTpa().getId() :null;
        this.tpaName = ipdInsuranceDetail.getTpa() !=null ?ipdInsuranceDetail.getTpa().getName() :null;

    }
}
