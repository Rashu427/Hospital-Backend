package com.nexdew.sum.healthcare.model.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrganisationRequest {


    @NotNull
    @NotBlank
    private String organisationName;
    @NotNull
    @NotBlank
    private String organisationDesc;

    private String organisationLogo;

    private String prefix;

            
}
