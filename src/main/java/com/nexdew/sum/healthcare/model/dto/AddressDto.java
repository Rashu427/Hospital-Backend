package com.nexdew.sum.healthcare.model.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AddressDto {

    private String id;

    private String addressLine;

    private String landmark;

    private String city;

    private String zipCode;

    private String state;

    private String country;


}
