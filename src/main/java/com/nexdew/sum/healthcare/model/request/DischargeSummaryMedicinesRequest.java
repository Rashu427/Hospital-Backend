package com.nexdew.sum.healthcare.model.request;

import com.nexdew.sum.healthcare.entity.ControlUnit;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DischargeSummaryMedicinesRequest {

    private String id;
    private String dosageId;
    private String whenId;
    private String frequencyId;
    private String notes;
    private int days;
    @NotNull(message = "MedicineId  cannot be null")
    private String medicineId;
    private String dischargeSummaryId;



}
