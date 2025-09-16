package com.nexdew.sum.healthcare.model.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class PatientDischargeRequest {


    @NotNull(message = "Please provide a valid patient id")
    @NotBlank(message = "Please provide a valid patient id")
    private String patientId;
    @NotNull(message = "Please provide a valid room id")
    @NotBlank(message = "Please provide a valid room id")
    private String roomId;
    @NotNull(message = "Please provide a valid ipdId id")
    @NotBlank(message = "Please provide a valid ipdId id")
    private String ipdId;
    @NotNull(message = "Please provide a valid dischargeMode")
    @NotBlank(message = "Please provide a valid validDischargeMode")
    private String dischargeMode;
    @NotNull(message = "Please provide a valid ward id")
    @NotBlank(message = "Please provide a valid ward id")
    private String wardId;
    @NotNull(message = "Please provide a valid bedId id")
    @NotBlank(message = "Please provide a valid BedId id")
    private String bedId;
    @NotNull(message = "Please provide a valid conditionAtDischarge")
    @NotBlank(message = "Please provide a valid conditionAtDischarge")
    private String conditionAtDischarge;

    private Date dischargeDate;

}
