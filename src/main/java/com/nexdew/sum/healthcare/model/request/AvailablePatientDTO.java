package com.nexdew.sum.healthcare.model.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AvailablePatientDTO extends CommonRequestParam {

    @NotNull(message = "Please enter a valid hospital id.")
    private String hospitalId;

    @NotNull(message = "Enter a valid phone number")
    private String mobileNumber;
}
