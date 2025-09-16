package com.nexdew.sum.healthcare.model.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddServiceRequest {

    private String orderId;

    @NotBlank
    @NotNull
    private String hospitalId;

    private String entityId;

    @NotNull
    private List<ServiceRequest> services;

    @Min(0)
    @NotNull
    private double totalAmount;

    private String userProfileId;


    @Valid
    private List<PaymentDto> paymentDtoList;

}
