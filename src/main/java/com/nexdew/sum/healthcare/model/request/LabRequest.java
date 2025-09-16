package com.nexdew.sum.healthcare.model.request;

import com.nexdew.sum.healthcare.entity.LabTest;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LabRequest {

    private String id;

    private String hospitalId;

    @NotNull(message = "Name cannot be null")
    @NotBlank(message = "Name cannot be blank")
    private String testName;

    @NotNull(message = "Code cannot be null")
    @NotBlank(message = "Code cannot be blank")
    private String code;

    private String testMethod;

    private String order;

    @Min(0)
    @Max(100000)
    private Double mrpAmount;

    @Min(0)
    @Max(100000)
    private Double splAmount;

    @Min(0)
    @Max(100000)
    private Double cghsAmount;

    @NotNull(message = "Name cannot be null")
    @NotBlank(message = "Name cannot be blank")
    private String mainGroupId;

    @Size(min = 1)
    private List<LabTestItemRequest> labTestItems;

    public LabRequest(LabTest lab) {
        this.id = lab.getId();
        this.hospitalId = lab.getHospital().getId();
        this.testName = lab.getTestName();
        this.code = lab.getCode();
        this.testMethod = lab.getTestMethod();
        this.order = lab.getOrderSequence();
        this.mrpAmount = lab.getMrpAmount();
        this.splAmount = lab.getSplAmount();
        this.cghsAmount = lab.getCghsAmount();
        this.mainGroupId = lab.getMainGroup().getId();
    }

}
