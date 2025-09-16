package com.nexdew.sum.healthcare.model.response;

import com.nexdew.sum.healthcare.entity.LabTest;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LabResponse {

    private String labId;

    private String testName;

    private String code;

    private Double mrpAmount;

    private Double cghsAmount;

    private Date lastModifiedDate;

    public LabResponse(LabTest labTest){
        this.labId=labTest.getId();
        this.testName=labTest.getTestName();
        this.code=labTest.getCode();
        this.cghsAmount=labTest.getCghsAmount();
        this.mrpAmount= labTest.getMrpAmount();
        this.lastModifiedDate = labTest.getLastModifiedDate();
    }

}
