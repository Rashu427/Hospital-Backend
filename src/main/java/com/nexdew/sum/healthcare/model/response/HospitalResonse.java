package com.nexdew.sum.healthcare.model.response;

import com.nexdew.sum.healthcare.entity.Branch;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.util.ObjectUtils;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HospitalResonse {

    private String id;
    private String hospitalName;
    private String hospitalDesc;
    private String hospitalEmail;
    private String userId;
    private UserDropDownDTO userDropDown;
    private String organisationId;
    private String mobileNumber;
    private List<String> moduleList;
    private String logo;
    private AddressResponseDTO address;

    public HospitalResonse(Branch hospital) {
        this.id = hospital.getId();
        this.hospitalName = hospital.getName();
        this.hospitalDesc = hospital.getDesc();
        this.hospitalEmail = hospital.getEmail();
        this.organisationId = hospital.getOrganisation().getId();
        this.mobileNumber = hospital.getContactNo();
        this.logo = hospital.getLogo();
        this.address = AddressResponseDTO.builder()
                .addressLine(hospital.getAddressLine())
                .city(!ObjectUtils.isEmpty(hospital.getCity()) ? hospital.getCity().getId() : null)
                .cityName(!ObjectUtils.isEmpty(hospital.getCity()) ? hospital.getCity().getName() : null)
                .state(!ObjectUtils.isEmpty(hospital.getState()) ? hospital.getState().getId() : null)
                .stateName(!ObjectUtils.isEmpty(hospital.getState()) ? hospital.getState().getName() : null)
                .country(!ObjectUtils.isEmpty(hospital.getCountry()) ? hospital.getCountry().getId() : null)
                .countryName(!ObjectUtils.isEmpty(hospital.getCountry()) ? hospital.getCountry().getName() : null)
                .zipCode(hospital.getZipcode())
                .landmark(hospital.getLandmark())
                .build();
    }
}
