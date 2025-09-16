package com.nexdew.sum.healthcare.model.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class GetReferredUserRequest extends FilterRequest {

    private String type;

    private String mobileNumber;

    @NotNull
    @NotBlank
    private String hospitalId;
}
