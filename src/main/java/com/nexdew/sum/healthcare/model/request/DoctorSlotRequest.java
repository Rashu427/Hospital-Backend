package com.nexdew.sum.healthcare.model.request;

import com.nexdew.sum.healthcare.model.response.DoctorDropDownDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DoctorSlotRequest {

    @NotNull(message = "DoctorId cannot be null")
    @NotBlank(message = "DoctorId cannot be blank")
    private String doctorId;

    @NotNull(message = "HospitalId cannot be null")
    @NotBlank(message = "HospitalId cannot be blank")
    private String hospitalId;

    @Min(0)
    @Max(240)
    private Integer slotDuration;

    @Valid
    private List<SlotRequest> slotRequests;

    private DoctorDropDownDTO doctor;
}
