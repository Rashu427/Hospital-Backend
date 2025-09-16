package com.nexdew.sum.healthcare.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OpdDetailsResponse {

    private PatientResponse patientDetails;
    private List<TransactionDto> transactionDto;
    private OrderDto orderDto;
    private OpdResponse opd;
}
