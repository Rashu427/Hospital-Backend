package com.nexdew.sum.healthcare.model.dto;

import lombok.*;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FeaturePermissionDto implements Serializable {
    private String id;
    private String name;
    private ModuleDto module;
    private String logo;
    private String type;
    private List<PermissionDto> permissions;
}
