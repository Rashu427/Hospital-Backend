package com.nexdew.sum.healthcare.model.response;

import com.nexdew.sum.healthcare.constants.BedStatus;
import com.nexdew.sum.healthcare.entity.Bed;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class BedResponse {

    private String id;

    private String bedNumber;

    private BedStatus bedStatus;

    public BedResponse (Bed bed)
    {
        this.id = bed.getId();
        this.bedNumber = bed.getBedNumber();
        this.bedStatus = bed.getBedStatus();
    }
}
