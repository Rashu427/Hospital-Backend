package com.nexdew.sum.healthcare.model.request;

import com.nexdew.sum.healthcare.constants.PatientServiceType;
import lombok.Data;

import java.util.Date;

@Data
public class OpdReportRequest {
    private String userId;
    private PatientServiceType servicesType;
    private Date fromDate;
    private Date toDate;
    private String groupBy;
    private String doctorId;
    private String hospitalId;

}
