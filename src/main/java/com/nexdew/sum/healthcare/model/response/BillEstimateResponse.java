package com.nexdew.sum.healthcare.model.response;

import com.nexdew.sum.healthcare.constants.OrderStatus;
import com.nexdew.sum.healthcare.model.dto.PatientServiceRecordDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BillEstimateResponse {
    private String ipdId;
    private String ipdNumber;
    private Date ipdRegistrationDate;
    private Double estimatedDiscount;
    private Double estimatedAmount;
    private Double receivedAmount;
    private Double balance;
    private Double orderDiscount;
    private Date orderDate;
    private OrderStatus orderStatus;
    private String orderDiscountAuthorityId;
    private String orderId;
    private PatientResponse patientResponse;
    private List<PatientServiceRecordDTO> patientServices;
}
