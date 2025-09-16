package com.nexdew.sum.healthcare.model.dto;

import lombok.*;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FeatureDto implements Serializable {
    private String id;
    private String name;
    private ModuleDto module;
    private String moduleId;
    private Boolean status;
    private String description;
    private String logo;
    private List<PermissionDto> permissions;
}
