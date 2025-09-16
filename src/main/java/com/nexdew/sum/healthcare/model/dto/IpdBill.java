package com.nexdew.sum.healthcare.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IpdBill {

    @NotNull
    @NotBlank
    private String ipdId;
    private String orderId;
    private double orderAmount;
    private double orderNetAmount;
    private double orderDiscount;
    private double paidAmount;
    private Date orderDate;
    private String orderDiscountAuthority;
    private boolean clearInvoice;

    @Size(min = 1)
    private List<IpdBillItem> billItems;

}
