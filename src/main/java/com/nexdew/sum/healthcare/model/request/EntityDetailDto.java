package com.nexdew.sum.healthcare.model.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EntityDetailDto
{
    private String id;
    private Double amount;
    private Date registrationDateAndTime;
    private String bankCash;
    private String paymentRefNo;
    private String pushNotifications;
    private String category;
    private String discountAuthorityId;
    private String discount;
    private String opdType;
    private String refferedBy;
    private Double weight;
    private String weightUnit;
    private String preExistingDisease;
    private Integer quantity;
    private String serviceId;

}
