package com.nexdew.sum.healthcare.model.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeleteRequest {

    @NotNull(message = "Id must not be null or blank.")
    @NotBlank(message = "Id must not be null or blank.")
    private String id;

    @NotNull(message = "Remark must not be null or blank.")
    @NotBlank(message = "Remark must not be null or blank.")
    private String remark;
}
