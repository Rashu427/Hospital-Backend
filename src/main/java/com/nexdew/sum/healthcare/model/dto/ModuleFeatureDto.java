package com.nexdew.sum.healthcare.model.dto;

import lombok.*;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ModuleFeatureDto implements Serializable {
    private String id;
    private String name;
    private String logo;
    private String description;
    private String type;
    private List<FeaturePermissionDto> features;
}
