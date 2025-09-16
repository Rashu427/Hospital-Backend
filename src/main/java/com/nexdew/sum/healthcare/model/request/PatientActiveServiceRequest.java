package com.nexdew.sum.healthcare.model.request;

import com.nexdew.sum.healthcare.constants.PatientServiceType;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class PatientActiveServiceRequest {
    private String mode;
    private String entityId;
    private Boolean status;
    List<PatientServiceType> patientServiceTypes;
}
