package com.nexdew.sum.healthcare.model.request;

import com.nexdew.sum.healthcare.constants.DischargeSummaryType;
import com.nexdew.sum.healthcare.entity.ControlUnit;
import com.nexdew.sum.healthcare.entity.DischargeSummaryMedicine;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DischargeSummaryRequest {

    private UUID id;

    @NotNull(message = "SummaryType cannot be null")
    private DischargeSummaryType summaryType;
    private String weightOnAdmission;
    private String weightOnDischarge;
    private String chiefComplaints;
    private String presentHistory;
    private String obstetricalHistory;
    private String familyHistory;
    private String drugHistory;
    private String allergy;
    private String medicalPastHistory;
    private String surgicalPastHistory;
    private String generalCondition;
    private String bloodPressure;
    private String pulse;
    private String respRate;
    private String temperature;
    private String cns;
    private String cvs;
    private String chest;
    private String operativeFindings;
    private String significantFindings;
    private String procedures;
    private String investigations;
    private String courseInHospital;
    private String conditionAtDischarge;
    private String adviceOnDischarge;
    private String diet;
    private String physicalActivity;
    private String followUp;
    private  String emergencyContactNo;
    private  String whenToObtainUrgentCare;
    private Date followUpDate;
    private ControlUnit diagnosis;
    @NotNull(message = "Doctor Details cannot be null")
    private String doctorId;
    @NotNull(message = "Ipd Id cannot be null")
    private String ipdDetailId;
    @NotNull(message = "Hospital  Details cannot be null")
    private String hospitalId;
    List<DischargeSummaryMedicinesRequest> dischargeSummaryMedicines;


}
