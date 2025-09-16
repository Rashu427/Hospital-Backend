package com.nexdew.sum.healthcare.model.request;
import com.nexdew.sum.healthcare.constants.PatientServiceMode;
import com.nexdew.sum.healthcare.constants.PatientServiceType;
import com.nexdew.sum.healthcare.entity.PatientServiceRecord;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PatientServiceDetail {
        private String id;
        private  String entityId;
        private  String doctorId;
        private PatientServiceType patientServiceType;
        private PatientServiceMode patientServiceMode;
        private Integer qty;
        private  double charges;
        private double amount;
        private double discount;
        private double netAmount;
        private  String discountAuthority;
        private  String departmentId;
        private  boolean defaultService;
        private Date endDate;
        private  String packageId;
        private  Date startDate;
        private  String ipdId;
        private String opdId;
        private Integer frequency;
        private String patientId;
        private  boolean status;
        private String procedureName;
        private boolean recurring;
        private String hospitalId;
        private String organisationId;

        public  PatientServiceDetail(PatientServiceRecord patientServiceRecord) {
                this.id= patientServiceRecord.getId();
                this.doctorId=patientServiceRecord.getDoctor().getId();
                this.entityId= patientServiceRecord.getEntityId();
                this.patientServiceType=patientServiceRecord.getPatientServiceType();
                this.patientServiceMode=patientServiceRecord.getPatientServiceMode();
                this.discountAuthority=patientServiceRecord.getDiscountAuthority().getId();
                this.departmentId=patientServiceRecord.getDepartment().getId();
                this.defaultService=patientServiceRecord.getDefaultService();
                this.endDate=patientServiceRecord.getEndDate();
                this.packageId=patientServiceRecord.getPackageId();
                this.startDate=patientServiceRecord.getStartDate();
                this.ipdId=patientServiceRecord.getIpdDetail().getId();
                this.frequency=patientServiceRecord.getFrequency();
                this.charges=patientServiceRecord.getCharges();
                this.amount=patientServiceRecord.getAmount();
                this.netAmount=patientServiceRecord.getNetAmount();
                this.qty=patientServiceRecord.getQty();
                this.discount=patientServiceRecord.getDiscount();
                this.status=patientServiceRecord.getStatus();
                this.patientId=patientServiceRecord.getPatient().getId();
                this.opdId=patientServiceRecord.getOpd().getId();
                this.procedureName = patientServiceRecord.getProcedureName();
                this.hospitalId = patientServiceRecord.getHospital().getId();
                this.organisationId = patientServiceRecord.getOrganisation().getId();
        }
}
