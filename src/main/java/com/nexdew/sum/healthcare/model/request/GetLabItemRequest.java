package com.nexdew.sum.healthcare.model.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GetLabItemRequest {

    @NotNull(message = "Hospital Id can't be null.")
    @NotBlank(message = "Hospital Id can't be empty.")
    private String hospitalId;

    private Integer pageNumber;
    private Integer pageSize;
    private String sortDirection;
    private String sortField;
}
