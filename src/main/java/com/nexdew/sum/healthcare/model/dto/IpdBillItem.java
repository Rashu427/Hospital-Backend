package com.nexdew.sum.healthcare.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IpdBillItem {
    @NotNull
    private double amount;
    @NotNull
    private double charges;
    @NotNull
    private boolean deleted;
    @NotNull
    private double netAmount;
    private String orderItemId;
    @NotNull
    private int quantity;
    @NotNull
    private Date serviceDate;
    @NotNull
    private String serviceId;
    private double discount;
    private String discountAuthorityId;

}
