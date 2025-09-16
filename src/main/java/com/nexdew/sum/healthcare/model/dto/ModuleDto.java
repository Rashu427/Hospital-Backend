package com.nexdew.sum.healthcare.model.dto;

import com.nexdew.sum.healthcare.constants.ModuleType;
import lombok.*;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ModuleDto implements Serializable {
    private String id;
    private String name;
    private String logo;
    private String description;
    private Boolean status;
    private ModuleType moduleType;
    private Double price;
    private List<FeatureDto> features;
}
