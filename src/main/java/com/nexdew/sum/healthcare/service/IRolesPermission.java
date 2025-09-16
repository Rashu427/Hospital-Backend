package com.nexdew.sum.healthcare.service;


import com.nexdew.sum.healthcare.entity.Features;
import com.nexdew.sum.healthcare.entity.Roles;
import com.nexdew.sum.healthcare.model.dto.ModuleFeatureDto;
import com.nexdew.sum.healthcare.model.request.BaseRequest;
import com.nexdew.sum.healthcare.model.request.RolesPermissionRequest;

import java.security.NoSuchAlgorithmException;
import java.security.Principal;
import java.util.List;

public interface IRolesPermission {
   public String createRolePermission(RolesPermissionRequest  rolesPermissionRequet, Principal principal) throws NoSuchAlgorithmException;

   public String updateRolePermission(RolesPermissionRequest  rolesPermissionRequet, Principal principal) throws NoSuchAlgorithmException;

   List<ModuleFeatureDto> getAllPermissionOfUser(String id, String orgId, String hospId);

   public List<Features> getAllFeatureByUser(Principal principal);
   public RolesPermissionRequest getRoleById(String id);
   public List<Roles> getAllRoles(BaseRequest baseRequest);
   public String deleteRoleById(String roleId);
   
}
