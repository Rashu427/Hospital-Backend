package com.nexdew.sum.healthcare.model.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class IpdBedRequest {

    @NotNull(message = "Please provide a valid Ipd Details")
    @NotBlank(message = "Please provide a valid Ipd Details")
    private String ipdId;
    @NotNull(message = "Please provide a valid Bed Details")
    @NotBlank(message = "Please provide a valid Bed Details")
    private String currentBedId;
    @NotNull(message = "Please provide a valid Bed Details")
    @NotBlank(message = "Please provide a valid Bed Details")
    private String newBedId;

    @NotNull(message = "Please provide a valid Date")
    private  Date roomTransferDate;


}
