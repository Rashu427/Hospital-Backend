package com.nexdew.sum.healthcare.model.response;

import com.nexdew.sum.healthcare.entity.TPA;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TPADropDownDTO {
    private String id;
    private String name;

    public  TPADropDownDTO(TPA tpa)
    {
        this.id=tpa.getId();
        this.name=tpa.getName();
    }
}
