package com.nexdew.sum.healthcare.model.request;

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
public class CreateReferredRequest {

    private String id;

    @NotNull
    @NotBlank
    private String type;

    @NotNull
    @NotBlank
    private String name;

    private String mobileNumber;

    @NotNull
    @NotBlank
    private String hospitalId;
}
