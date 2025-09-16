package com.nexdew.sum.healthcare.model.request;

import lombok.*;

import java.util.List;

@Getter
@Setter
@Data
@NoArgsConstructor
public class RolesPermissionRequest {

    private String roleName;
    private String roleId;
    private String organisationId;
    private String hospitalId;
    private List<String> permissionIds;

}
