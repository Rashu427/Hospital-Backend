package com.nexdew.sum.healthcare.model.request;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SaveExpenseRequest {

    private String id;

    @NotNull(message = "Please select a valid type.")
    @NotBlank(message = "Please select a valid type.")
    private String type;

    @NotNull(message = "Please add a valid amount")
    private double amount;

    @NotNull(message = "Please select a valid approver.")
    @NotBlank(message = "Please select a valid approver.")
    private String approvedById;

    private String receiverOutSideStaff;

    private String receiverFromStaffId;

    @NotNull(message = "Please select a valid type.")
    private boolean receiverFromStaff;

    @NotNull(message = "Hospital Id must not be empty.")
    @NotBlank(message = "Hospital Id must not be empty.")
    private String hospitalId;

}
