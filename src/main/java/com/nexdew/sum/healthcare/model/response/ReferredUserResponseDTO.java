package com.nexdew.sum.healthcare.model.response;

import com.nexdew.sum.healthcare.entity.ReferredUser;
import com.nexdew.sum.healthcare.model.dto.ControlUnitDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReferredUserResponseDTO {

    private String id;
    private ControlUnitDTO type;
    private String name;

    private String mobileNumber;
    private Date createdDate;

    public ReferredUserResponseDTO(ReferredUser referredUser) {
        this.id = referredUser.getId();
        this.type = new ControlUnitDTO(referredUser.getType());
        this.name = referredUser.getName();
        this.mobileNumber = referredUser.getMobileNumber();
        this.createdDate = referredUser.getCreatedDate();
    }
}
