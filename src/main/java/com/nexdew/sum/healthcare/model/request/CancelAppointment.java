package com.nexdew.sum.healthcare.model.request;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CancelAppointment {

    private String appointmentId;

    private String mobileNumber;
}
