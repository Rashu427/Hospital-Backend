package com.nexdew.sum.healthcare.controller;

import com.nexdew.sum.healthcare.config.SessionUtil;
import com.nexdew.sum.healthcare.entity.Features;
import com.nexdew.sum.healthcare.entity.Roles;
import com.nexdew.sum.healthcare.model.dto.ModuleFeatureDto;
import com.nexdew.sum.healthcare.model.request.BaseRequest;

import com.nexdew.sum.healthcare.model.request.RolesPermissionRequest;
import com.nexdew.sum.healthcare.service.IRolesPermission;
import com.nexdew.sum.healthcare.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.security.NoSuchAlgorithmException;
import java.security.Principal;
import java.util.List;


@RequiredArgsConstructor
@RestController
@RequestMapping("permission/")
public class PermissionController {
   private final IRolesPermission rolePermission;

    @PostMapping("create")
    public ResponseEntity<ApiResponse> addRolePermissions(@RequestBody RolesPermissionRequest rolesPermissionRequest, Principal principal) throws NoSuchAlgorithmException {
        String permission = rolePermission.createRolePermission(rolesPermissionRequest, principal);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND,"Role permissions create successfully",permission),
                HttpStatus.OK);
    }

    @PutMapping("update")
    public ResponseEntity<ApiResponse> updateRolePermissions(@RequestBody RolesPermissionRequest rolesPermissionRequest, Principal principal) throws NoSuchAlgorithmException {
        String permission = rolePermission.updateRolePermission(rolesPermissionRequest, principal);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND,"Role permissions Updated successfully",permission),
                HttpStatus.OK);
    }

    @PostMapping("/get")
    public ResponseEntity<ApiResponse> getAllRoles(@RequestBody BaseRequest baseRequest){
        List<Roles> allRoles = rolePermission.getAllRoles(baseRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND,"Fetch all active user roles",allRoles),
                HttpStatus.OK);
    }

    @GetMapping("/get/permissions")
    public ResponseEntity<ApiResponse> getAllPermissionsOfUser(@RequestParam("hospitalId") String hospitalId, @RequestParam("organisationId") String organisationId, HttpSession httpSession){
          List<ModuleFeatureDto> allPermissionOfUser = rolePermission.getAllPermissionOfUser(SessionUtil.getCurrentUserId(httpSession), organisationId, hospitalId );
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND,"Fetch  all active user permission",allPermissionOfUser),
                HttpStatus.OK);
    }

    @GetMapping("/get/features")
    public ResponseEntity<ApiResponse> getAllFeatureOfUser(Principal principal){
    List<Features> allFeatureByUser = rolePermission.getAllFeatureByUser(principal);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND,"Fetch  all active user features",allFeatureByUser),
                HttpStatus.OK);
    }

    @GetMapping("/{roleId}")
    public ResponseEntity<ApiResponse> getRole(@PathVariable String roleId){
        RolesPermissionRequest roles = rolePermission.getRoleById(roleId);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND,"Fetch role by id",roles),
                HttpStatus.OK);
    }
    
    @DeleteMapping("/{roleId}")
    public ResponseEntity<ApiResponse> deleteRoleId(@PathVariable String roleId){
        String roles = rolePermission.deleteRoleById(roleId);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND,"role",roles),
                HttpStatus.OK);
    }
    
    

}
