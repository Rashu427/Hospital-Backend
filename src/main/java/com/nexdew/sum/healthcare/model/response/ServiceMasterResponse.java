package com.nexdew.sum.healthcare.model.response;

import com.nexdew.sum.healthcare.constants.ServicesTypes;
import com.nexdew.sum.healthcare.entity.LabTest;
import com.nexdew.sum.healthcare.entity.Package;
import com.nexdew.sum.healthcare.entity.Service;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServiceMasterResponse {

    private String id;

    private String serviceName;

    private String serviceType;

    private double opdCharges;

    private double ipdCharges;

    private boolean chargesEditable;

    private String echsNumber;

    private boolean discountAvailable;

    private boolean defaultService;
    private String serviceCodeNumber;
    private  String departmentId;


    public ServiceMasterResponse(Service sm){
        this.id = sm.getId();
        this.serviceName = sm.getServiceName();
        this.serviceType = sm.getServiceType().name();
        this.opdCharges = sm.getOpdCharges();
        this.ipdCharges = sm.getIpdCharges();
        this.chargesEditable = sm.isChargesEditable();
        this.echsNumber = sm.getEchsNumber();
        this.discountAvailable = sm.isDiscountAvailable();
        this.defaultService = sm.isDefaultService();
        this.serviceCodeNumber = sm.getServiceCodeNumber();
        this.departmentId=sm.getDepartmentId();
    }

    public ServiceMasterResponse(LabTest lab) {
        this.id = lab.getId();
        this.serviceName = lab.getTestName();
        this.serviceType = ServicesTypes.LAB_TEST.toString();
        this.opdCharges = lab.getMrpAmount()!=null?lab.getMrpAmount():0;
        this.ipdCharges = lab.getMrpAmount()!=null?lab.getMrpAmount():0;
        this.chargesEditable = true;
        this.echsNumber = "";
        this.discountAvailable = true;
        this.serviceCodeNumber = lab.getCode();
    }

    public ServiceMasterResponse(Package p) {
        this.id = p.getId();
        this.serviceName = p.getName();
        this.serviceType = ServicesTypes.PACKAGE.toString();
        this.opdCharges = p.getAmount();
        this.ipdCharges = p.getAmount();
        this.chargesEditable = p.isChargesEditable();
        this.echsNumber = "";
        this.discountAvailable = p.isDiscountAvailable();
    }
}
