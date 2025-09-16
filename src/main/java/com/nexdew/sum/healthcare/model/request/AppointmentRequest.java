package com.nexdew.sum.healthcare.model.request;

import com.nexdew.sum.healthcare.constants.Gender;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentRequest {

    private String id;

    @NotNull(message = "Please provide a valid doctor id")
    @NotBlank(message = "Please provide a valid doctor id")
    private String doctorId;

    @NotNull(message = "Please provide a valid hospital id.")
    @NotBlank(message = "Please provide a valid hospital id.")
    private String hospitalId;

    @NotNull(message = "Please provide a valid appointment number.")
    @NotBlank(message = "Please provide a valid appointment number.")
    private String appointmentNumber;

    private String salutation;

    @NotNull(message = "Please provide a valid patient name.")
    @NotBlank(message = "Please provide a valid patient name.")
    private String firstName;

    private String lastName;

    @NotNull(message = "Please provide a father/spouse name.")
    @NotBlank(message = "Please provide a valid father/spouse name.")
    private String fatherOrSpouseName;

    private Date dob;

    private Gender gender;

    @NotNull(message = "Please provide a valid mobile number.")
    @NotBlank(message = "Please provide a valid mobile number.")
    private String mobileNumber;

    private String appointmentInfo;

    @NotNull(message = "Please provide a valid appointment date.")
    private Date appointmentDate;

    @NotNull(message = "Please provide a valid appointment start time.")
    private Date appointmentStartTime;

    @NotNull(message = "Please provide a valid appointment end time.")
    private Date appointmentEndTime;

    @NotNull(message = "Please provide a valid doctor slot id.")
    @NotBlank(message = "Please provide a valid doctor slot id.")
    private String doctorSlotId;
}
