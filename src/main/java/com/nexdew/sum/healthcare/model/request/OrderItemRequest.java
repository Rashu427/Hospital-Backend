package com.nexdew.sum.healthcare.model.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderItemRequest {
    @Min(0)
    @Max(100000)
    private double amount;
    private double discount;
    @Min(0)
    @Max(100000)
    private double finalAmount;

    private String discountAuthorityId;

    private int quantity;
}
