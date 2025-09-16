package com.nexdew.sum.healthcare.model.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DoctorFeeRequest {

    @NotNull
    @NotBlank
    private String doctorId;

    @NotNull
    @NotBlank
    private String categoryId;

    @NotNull
    private List<OpdFee> opdFees;

}

