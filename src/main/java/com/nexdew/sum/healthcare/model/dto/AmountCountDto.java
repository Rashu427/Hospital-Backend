package com.nexdew.sum.healthcare.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AmountCountDto {

    private Long count;

    private Double amount;
}
