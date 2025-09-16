package com.nexdew.sum.healthcare.model.dto;

import com.nexdew.sum.healthcare.entity.Branch;
import lombok.*;
import org.springframework.util.ObjectUtils;

import java.io.Serializable;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class HospitalDto implements Serializable {
    private String id;
    private String name;
    private String email;
    private String contactNo;
    private String address;
    private String logo;
    private String adddressLine;
    private String cityId;
    private String cityName;
    private String stateId;
    private String stateName;
    private String zipcode;
    private String landmark;
    private String countryId;
    private String countryName;


    public HospitalDto(Branch branch) {
        this.id = branch.getId();
        this.name = branch.getName();
        this.email = branch.getEmail();
        this.contactNo = branch.getContactNo();
        this.address = branch.getDesc();
        this.logo = branch.getLogo();
        this.adddressLine = branch.getAddressLine();
        this.cityId = (!ObjectUtils.isEmpty(branch.getCity()) ? branch.getCity().getId().toString() : null);
        this.stateId = (!ObjectUtils.isEmpty(branch.getState() ) ? branch.getState().getId() + "" : null);
        this.countryId = (!ObjectUtils.isEmpty(branch.getCountry() ) ? branch.getCountry().getId().toString() : null);
        this.cityName = branch.getCity().getName();
        this.stateName = branch.getState().getName();
        this.countryName = branch.getCountry().getName();
        this.zipcode = branch.getZipcode();
        this.landmark = branch.getLandmark();
    }
}
