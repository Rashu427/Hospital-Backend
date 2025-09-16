package com.nexdew.sum.healthcare.model.dto;


import com.nexdew.sum.healthcare.entity.ControlUnit;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ControlUnitDTO {
    private String id;

    private String type;

    private String value;

    private String description;

    public ControlUnitDTO(ControlUnit controlUnit) {
        this.id = controlUnit.getId();
        this.type = controlUnit.getType();
        this.value = controlUnit.getValue();
        this.description = controlUnit.getDescription();
    }
}
