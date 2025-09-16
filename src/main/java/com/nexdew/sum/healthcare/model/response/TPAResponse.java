package com.nexdew.sum.healthcare.model.response;

import com.nexdew.sum.healthcare.entity.ControlUnit;
import com.nexdew.sum.healthcare.entity.TPA;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TPAResponse {

    private String  name;

    private String id;
   private  ControlUnit agent;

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
    private Double creditLimit;
  private String dealingPerson;
  private String nameBank;
  private String customerRemarks;
  private String otherRemarks;

  private String holdDispatchDays;
  private String dealOtherCompany;
  private String saleExecutiveRemarks;



  public  TPAResponse(TPA tpa)
    {
      this.id = tpa.getId();
      this.name=tpa.getName();
      this.agent=tpa.getAgent();
      this.contactPerson=tpa.getContactPerson();
      this.address=tpa.getAddress();
      this.telephone=tpa.getTelephone();
      this.state=tpa.getState();
      this.city=tpa.getCity();
      this.email=tpa.getEmail();
      this.mobile=tpa.getMobile();
      this.pincode=tpa.getPincode();
      this.saleTaxNo=tpa.getSaleTaxNo();
      this.payTermsNo = tpa.getPayTermsNo();
      this.creditLimit = tpa.getCreditLimit();
      this.dealingPerson=tpa.getDealingPerson();
      this.nameBank=tpa.getNameBank();
      this.customerRemarks = tpa.getCustomerRemarks();
      this.otherRemarks = tpa.getOtherRemarks();
      this.holdDispatchDays=tpa.getHoldDispatchDays();
      this.dealOtherCompany = tpa.getDealOtherCompany();
      this.saleExecutiveRemarks = tpa.getSaleExecutiveRemarks();


    }

}
