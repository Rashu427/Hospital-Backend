package com.nexdew.sum.healthcare.model.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DiscountAuthorityRequest {


    @NotNull
    @NotBlank
    private String authorityId;

    private boolean status;

    @Min(0)
    @Max(99)
    private double limitPercentage;

    @NotNull
    private double limitAmount;

    @NotNull
    @NotBlank
    private String hospitalId;


}
