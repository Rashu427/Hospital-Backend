package com.nexdew.sum.healthcare.model.dto;

import com.nexdew.sum.healthcare.entity.IpdCareTakerDetail;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CareTakerDto {
    private String id;

    private String name;

    private String relation;

    private String mobileNumber;

    private String address;

    private Boolean status;

    public CareTakerDto(IpdCareTakerDetail ipdCareTakerDetail) {
        this.id = ipdCareTakerDetail.getId();
        this.name = ipdCareTakerDetail.getName();
        this.relation = ipdCareTakerDetail.getRelation().getId();
        this.mobileNumber = ipdCareTakerDetail.getMobile();
        this.address = ipdCareTakerDetail.getAddress();

    }


}
