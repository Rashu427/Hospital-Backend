package com.nexdew.sum.healthcare.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AppointmentSlot {
    private String doctorSlotId;
    private Date appointmentStartTime;
    private Date appointmentEndTime;
    private Boolean booked;
}
