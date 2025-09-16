package com.nexdew.sum.healthcare.model.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RoomRequest {
    private String id;
    @NotNull(message = "Please provide a valid ward id")
    @NotBlank(message = "Please provide a valid ward id")
    private String wardId;
    @NotNull(message = "Please provide a valid room number")
    @NotBlank(message = "Please provide a valid room number")
    private String roomNumber;
    @NotNull(message = "Please provide a valid charge")
    private double charge;
    @Valid
    private List<BedRequest> beds;
    @NotNull(message = "Please provide a valid hospital id")
    @NotBlank(message = "Please provide a valid hospital id")
    private String hospitalId;

    private boolean status;
}
