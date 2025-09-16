package com.nexdew.sum.healthcare.model.request;

import com.nexdew.sum.healthcare.model.dto.CareTakerDto;
import com.nexdew.sum.healthcare.model.dto.IpdBedDto;
import com.nexdew.sum.healthcare.model.dto.IpdInsuranceDetailDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class IpdRequest {

    private String hospitalId;
    private String organisationId;
    private ServiceDetails serviceDetails;
    private IpdInsuranceDetailDto tpaDetails;
    private IpdBedDto bedDetail;
    private List<CareTakerDto> careTakers;
    private CreatePersonalDetailRequest personalDetails;
    private CreateAddressRequest addressForm;
    private  RegistrationDetails registrationDetails;


}
