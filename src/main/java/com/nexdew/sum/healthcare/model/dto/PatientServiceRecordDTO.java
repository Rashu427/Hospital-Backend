package com.nexdew.sum.healthcare.model.dto;

import com.launchdarkly.shaded.org.checkerframework.checker.units.qual.A;
import com.nexdew.sum.healthcare.constants.PatientServiceMode;
import com.nexdew.sum.healthcare.constants.PatientServiceType;
import com.nexdew.sum.healthcare.constants.ServiceStatus;
import com.nexdew.sum.healthcare.entity.*;
import lombok.*;
import org.springframework.util.ObjectUtils;

import java.util.Date;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PatientServiceRecordDTO {

    private String id;
    private String entityId;
    private Date startDate;
    private Date endDate;
    private String ipdDetail;
    private String opdId;
    private String patient;
    private Boolean  recurring;
    private Integer frequency;
    public  Integer qty;
    private  double charges;
    private double amount;
    private double discount;
    private double netAmount;
    private Boolean defaultService;
    private Boolean status;
    private  String packageId;
    private String procedureName;
    private PatientServiceType patientServiceType;
    private PatientServiceMode patientServiceMode;
    private String department;
    private String departmentName;
    private String discountAuthority;
    private String doctorId;
    private String serviceStatus;
    private Date createdDate;
    private String serviceDescription;

    private String orderItemId;

    public boolean deleted = false;

    public  PatientServiceRecordDTO(PatientServiceRecord patientServiceRecord)
    {
        this.id = patientServiceRecord.getId();
        this.amount = patientServiceRecord.getAmount();
        this.defaultService = patientServiceRecord.getDefaultService();
        this.charges = patientServiceRecord.getCharges();
        this.department     = !ObjectUtils.isEmpty(patientServiceRecord.getDepartment()) ? patientServiceRecord.getDepartment().getId() : null;
        this.departmentName =  !ObjectUtils.isEmpty(patientServiceRecord.getDepartment()) ? patientServiceRecord.getDepartment().getValue() : null;
        this.discount = patientServiceRecord.getDiscount();
        this.discountAuthority = !ObjectUtils.isEmpty(patientServiceRecord.getDiscountAuthority()) ? patientServiceRecord.getDiscountAuthority().getId() : "";
        this.doctorId = patientServiceRecord.getDoctor().getId();
        this.startDate = patientServiceRecord.getStartDate();
        this.endDate = patientServiceRecord.getEndDate();
        this.opdId = ObjectUtils.isEmpty(patientServiceRecord.getOpd()) ? null : patientServiceRecord.getOpd().getId();
        this.ipdDetail = ObjectUtils.isEmpty(patientServiceRecord.getIpdDetail()) ? null : patientServiceRecord.getIpdDetail().getId();
        this.patient = patientServiceRecord.getPatient().getId();
        this.entityId = patientServiceRecord.getEntityId();
        this.procedureName = patientServiceRecord.getProcedureName();
        this.qty = patientServiceRecord.getQty();
        this.patientServiceType = patientServiceRecord.getPatientServiceType();
        this.patientServiceMode = patientServiceRecord.getPatientServiceMode();
        this.status = patientServiceRecord.getStatus();
        this.netAmount = patientServiceRecord.getNetAmount();
        this.recurring = patientServiceRecord.isRecurring();
        this.createdDate = patientServiceRecord.getCreatedDate();
    }
}
