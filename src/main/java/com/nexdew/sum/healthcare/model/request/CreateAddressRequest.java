package com.nexdew.sum.healthcare.model.request;


import com.nexdew.sum.healthcare.entity.Address;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateAddressRequest {

    private String id;

    @NotNull(message = "Please provide valid Address Details")
    @NotBlank(message = "Please provide  valid Address Details")
    private String addressLine;

    private String landmark;

    @NotNull(message = "Please provide a valid city")
    @NotBlank(message = "Please provide a valid city")
    private String city;

    private String zipcode;

    @NotNull(message = "Please provide a valid state")
    @NotBlank(message = "Please provide a valid state")
    private String state;


    @NotNull(message = "Please provide a valid country")
    @NotBlank(message = "Please provide a valid country")
    private String country;


    public CreateAddressRequest(Address address) {
        if(address == null) {
            return;
        }
        this.id = address.getId();
        this.addressLine = address.getAddressLine();
        this.city = String.valueOf(address.getCity().getId());
        this.state = String.valueOf(address.getState().getId());
        this.country = String.valueOf(address.getCountry().getId());
        this.landmark = address.getLandmark();
        this.zipcode = address.getZipcode();
    }

}
