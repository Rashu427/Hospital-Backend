package com.nexdew.sum.healthcare.model.dto;

import lombok.*;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserPermissionDto implements Serializable {
    private  ModuleDto moduleDto;
    private List<FeatureDto> featureDto;
}
