package com.nexdew.sum.healthcare.model.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PatientServiceRequest {

    @NotNull(message = "Patient Id can not be null")
    @NotBlank()
    private String patientId;

    private List<String> serviceType;

    private List<String> serviceId;

    private List<String> labId;

    private Date startDate;

    private Date endDate;

    private Integer page;

    private Integer size;


}
