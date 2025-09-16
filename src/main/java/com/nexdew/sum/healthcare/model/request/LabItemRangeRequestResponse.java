package com.nexdew.sum.healthcare.model.request;

import com.nexdew.sum.healthcare.constants.LabItemRangePatientType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LabItemRangeRequestResponse {
    private String labItemRangeId;
    private LabItemRangePatientType labItemRangePatientType;
    private Integer ageFrom;
    private Integer ageTo;
    private Double rangeFrom;
    private Double rangeTo;
    private boolean status;
}
