package com.nexdew.sum.healthcare.model.request;

import com.nexdew.sum.healthcare.model.dto.FeatureDto;
import com.nexdew.sum.healthcare.model.dto.ModuleDto;
import com.nexdew.sum.healthcare.model.dto.PermissionDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MasterRequest {

    List<ModuleDto> modules;
    List<FeatureDto> features;
    List<PermissionDto> permissions;
    ModuleDto module;

}
