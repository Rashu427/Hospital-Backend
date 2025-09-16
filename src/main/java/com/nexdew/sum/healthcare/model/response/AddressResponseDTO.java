package com.nexdew.sum.healthcare.model.response;

import com.nexdew.sum.healthcare.entity.Address;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddressResponseDTO implements Serializable {

    private String id;
    private String addressLine;
    private String landmark;

    private Long country;
    private String countryName;

    private Long state;
    private String stateName;
    private Long city;
    private String cityName;
    private String zipCode;

    public AddressResponseDTO(Address address) {
        this.id = address.getId();
        this.addressLine = address.getAddressLine();
        this.landmark = address.getLandmark();
        this.country = address.getCountry().getId();
        this.countryName = address.getCountry().getName();
        this.state = address.getState().getId();
        this.stateName = address.getState().getName();
        this.city =  address.getCity().getId();
        this.cityName = address.getCity().getName();
        this.zipCode = address.getZipcode();
    }

    public String getAddress() {
        return this.addressLine + " " + this.landmark + ", " + this.cityName + " - " + this.stateName + " -" + this.zipCode;
    }
}
