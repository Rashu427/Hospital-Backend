package com.nexdew.sum.healthcare.model.request;

import lombok.*;

import javax.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommonRequestParam {

    private String hospitalId;

    @NotNull(message = "Please enter a valid organisation id.")
    private String organisationId;
}
