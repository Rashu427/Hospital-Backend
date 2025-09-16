package com.nexdew.sum.healthcare.model.request;
import com.nexdew.sum.healthcare.constants.BedStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

import javax.validation.constraints.NotNull;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BedRequest {
    private String id;
    @NotNull(message = "Please provide a valid bed number")
    @NotBlank(message = "Please provide a valid bed number")
    private String bedNumber;
    private boolean status;
    private BedStatus bedStatus;
}
