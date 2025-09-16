package com.nexdew.sum.healthcare.model.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AvailableSlotRequest {

    @NotNull(message = "Doctor Id is mandatory")
    private String doctorId;

    @NotNull(message = "Appointment date is mandatory")
    private Date appointmentDate;

}
