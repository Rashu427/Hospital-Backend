package com.nexdew.sum.healthcare.model.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.nexdew.sum.healthcare.constants.IpdMode;
import com.nexdew.sum.healthcare.constants.IpdStatus;
import com.nexdew.sum.healthcare.constants.PaymentType;
import com.nexdew.sum.healthcare.entity.IpdDetail;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.util.ObjectUtils;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.xml.bind.annotation.adapters.XmlJavaTypeAdapters;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RegistrationDetails {


    private String ipdId;

    @NotNull
    @NotBlank
    private PaymentType paymentType;

    @NotNull
    @NotBlank
    private IpdMode mode;
    private String department;
    private String referredBy;

//    @JsonProperty(value="registrationDateAndTime")
//    @JsonProperty("registrationDateAndTime")
    @NotNull
    private Date regDateTime;
    private String ipdNumber;
    private String uhid;
    private String careOf;
    private Boolean isMlc;
    private Boolean isInsurance;
    private String doctorId;
    private String wardId;
    private String patientId;
    private IpdStatus ipdStatus;
    private String doctorName;
    private String paymentTypeValue;
    private String doctorSpeciality;

    public RegistrationDetails(IpdDetail ipdDetail) {
        this.ipdId = ipdDetail.getId();
        this.paymentType = ipdDetail.getPaymentType();
        this.mode = ipdDetail.getMode();
        this.ipdStatus = ipdDetail.getIpdStatus();
        this.uhid = ipdDetail.getPatient().getUhid();
        this.department = ipdDetail.getDepartment().getId();
        this.referredBy = !ObjectUtils.isEmpty(ipdDetail.getReferredBy()) ? ipdDetail.getReferredBy().getId() : null;
        this.doctorId = ipdDetail.getDoctor().getId();
        this.wardId = !ObjectUtils.isEmpty(ipdDetail.getBedDetails()) ? ipdDetail.getBedDetails() : null;
        this.patientId = ipdDetail.getPatient().getId();
        this.careOf = ipdDetail.getCareOf();
        this.isInsurance = ipdDetail.isInsurance();
        this.ipdNumber = ipdDetail.getIpdNumber();
        this.isMlc = ipdDetail.isMlc();
        this.regDateTime = ipdDetail.getRegDateTime();
        this.doctorName = ipdDetail.getDoctor().getPersonalDetail().getFirstName();
        this.doctorSpeciality = ipdDetail.getDoctor().getDesignation().getValue();
    }


}
