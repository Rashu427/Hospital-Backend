package com.nexdew.sum.healthcare.model.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OpdFee {

    private String id;

    @NotNull
    @NotBlank
    private String opdTypeId;

    @NotNull
    private Double fees;
}
