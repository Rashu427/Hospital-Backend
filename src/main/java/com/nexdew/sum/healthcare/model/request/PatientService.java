package com.nexdew.sum.healthcare.model.request;
import com.nexdew.sum.healthcare.constants.PatientServiceMode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PatientService {
    private String hospitalId;
    private String organisationId;
    private PatientServiceMode patientServiceMode;
    private List<PatientServiceDetail> patientServiceDetailList;
    private  String ipdId;
    private String opdId;
    private  String orderId;
    private  String patientId;
    private List<PaymentDto> paymentInfo;
}
