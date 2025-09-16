package com.nexdew.sum.healthcare.model.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class ServiceRequest {


    private String associatedDoctorId;

    @NotBlank
    @NotNull
    private String serviceId;

    @Min(0)
    @Max(100)
    private Integer quantity;

    @Min(0)
    @Max(100000)
    private double amount;

    @Min(0)
    @Max(100000)
    private double finalAmount;

    private String discountType;

    private double discount;

    private String serviceType;

    private EntityDetailDto entityDetails;
  /*
    private Date startDate;

    private Date endDate;

    private Boolean isRecurring;

   private Integer frequency;
  */

}
