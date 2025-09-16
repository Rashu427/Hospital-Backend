package com.nexdew.sum.healthcare.model.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IpdAdvanceDepositRequest {

    @NotNull
    @NotBlank
    private String ipdNumber;

    @NotNull
    private Double amount;
}
