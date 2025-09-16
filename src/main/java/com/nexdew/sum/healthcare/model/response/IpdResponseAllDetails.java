package com.nexdew.sum.healthcare.model.response;

import com.nexdew.sum.healthcare.model.dto.CareTakerDto;
import com.nexdew.sum.healthcare.model.dto.IpdInsuranceDetailDto;
import com.nexdew.sum.healthcare.model.dto.IpdServiceRecordDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class IpdResponseAllDetails {

    private IpdDetailResponse ipdResponse;
    private PatientResponse patientResponse;
    private CareTakerDto careTakerDto;
    private IpdInsuranceDetailDto ipdInsuranceDetailDto;
    private List<IpdServiceRecordDto> ipdServiceRecordDtoList;


}
