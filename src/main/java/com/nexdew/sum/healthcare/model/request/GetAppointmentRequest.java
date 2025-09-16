package com.nexdew.sum.healthcare.model.request;

import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;


@Data
@NoArgsConstructor
public class GetAppointmentRequest {

    @NotNull
    @NotBlank
    private String hospitalId;

    private String doctorId;

    private String mobileNumber;

    private String appointmentStartDate;

    private String appointmentEndDate;

    private String appointmentNumber;

    private String patientName;

    private Integer pageNumber;

    private Integer pageSize;

    private String sortField;

    private String sortDirection;

}
