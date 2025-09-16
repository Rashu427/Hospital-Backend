package com.nexdew.sum.healthcare.model.response;

import com.nexdew.sum.healthcare.constants.IpdStatus;
import com.nexdew.sum.healthcare.model.dto.CareTakerDto;
import com.nexdew.sum.healthcare.model.dto.IpdBedDto;
import com.nexdew.sum.healthcare.model.dto.IpdInsuranceDetailDto;
import com.nexdew.sum.healthcare.model.request.RegistrationDetails;
import com.nexdew.sum.healthcare.model.request.ServiceDetails;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class IpdResponseDetails {
    private ServiceDetails serviceDetails;
    private IpdInsuranceDetailDto tpaDetails;
    private IpdBedDto bedDetail;
    private List<CareTakerDto> careTakers;
    private PatientResponse personalDetails;
    private AddressResponseDTO addressForm;
    private RegistrationDetails registrationDetails;
    private IpdStatus ipdStatus;
    private String wardDetails;
}
