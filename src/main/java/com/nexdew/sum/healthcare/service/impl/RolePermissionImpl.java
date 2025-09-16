package com.nexdew.sum.healthcare.service.impl;

import com.nexdew.sum.healthcare.constants.ModuleType;
import com.nexdew.sum.healthcare.constants.RoleNameEnum;
import com.nexdew.sum.healthcare.entity.*;
import com.nexdew.sum.healthcare.exception.ResourceNotFoundExeception;
import com.nexdew.sum.healthcare.model.dto.FeaturePermissionDto;
import com.nexdew.sum.healthcare.model.dto.ModuleFeatureDto;
import com.nexdew.sum.healthcare.model.dto.PermissionDto;
import com.nexdew.sum.healthcare.model.request.BaseRequest;
import com.nexdew.sum.healthcare.model.request.RolesPermissionRequest;
import com.nexdew.sum.healthcare.repository.*;
import com.nexdew.sum.healthcare.service.IRolesPermission;
import com.nexdew.sum.healthcare.util.HealthCareUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import java.security.NoSuchAlgorithmException;
import java.security.Principal;
import java.util.*;
import java.util.stream.Collectors;


@Slf4j
@Service
@RequiredArgsConstructor
public class RolePermissionImpl  implements IRolesPermission {
      private final RolesRepository rolesRepository;
      private final UserRolesRepository userRolesRepository;
      private final UserRepository userRepository;
      private final RolesPermissionRepository rolesPermissionRepository;
      private final OrganisationModuleRepository organisationModuleRepository;
      private final BranchModuleRepository branchModuleRepository;
      private final OrganisationFeaturePermissionRepository organisationFeaturePermissionRepository;
      private final OrganisationFeatureRepository organisationFeatureRepository;

      @Transactional
    @Override
    public String createRolePermission(RolesPermissionRequest rolesPermissionRequest, Principal principal)  {

          Optional<User> currentUser = this.userRepository.findByMobileNumberIgnoreCaseAndStatusTrue(principal.getName());
               if(currentUser.isEmpty()) throw new ResourceNotFoundExeception("user not found");

               String uniqueId = null;
                   try {
                       uniqueId = HealthCareUtils.createUniqueId(rolesPermissionRequest.getRoleName() + new Date() + UUID.randomUUID());
                   } catch (Exception e) {
                       log.error(e.getMessage());
                   }
                   Roles roles = new Roles();
                   roles.setId(uniqueId);
                   roles.setName(rolesPermissionRequest.getRoleName());
                   roles.setOrganisation(currentUser.get().getOrganisation());
                   roles.setStatus(true);
                   if(!rolesPermissionRequest.getHospitalId().isEmpty()) {
                       Branch branch = new Branch();
                       branch.setId(rolesPermissionRequest.getHospitalId());
                       roles.setBranch(branch);
                   }
                   Roles roleData = this.rolesRepository.save(roles);

                   List<RolesPermission> list = new LinkedList<>();
                   rolesPermissionRequest.getPermissionIds().forEach(data -> {
                       String unId = null;
                       try {
                           unId = HealthCareUtils.createUniqueId(rolesPermissionRequest.getRoleName() + new Date() + UUID.randomUUID());
                       } catch (Exception e) {
                           log.error(e.getMessage());
                       }
                       RolesPermission rolesPermission = new RolesPermission();
                       rolesPermission.setId(unId);
                       rolesPermission.setRole(roleData);
                       Permission per = new Permission();
                       per.setId(data);
                       rolesPermission.setOrganisationFeaturePermission(organisationFeaturePermissionRepository.findById(data).get());
                       rolesPermission.setStatus(true);
                       list.add(rolesPermission);
                   });
                   this.rolesPermissionRepository.saveAll(list);
                   return "successfully created Role Permissions";

    }

    @Override
    @Transactional
    public String updateRolePermission(RolesPermissionRequest rolesPermissionRequest, Principal principal) throws NoSuchAlgorithmException {
          Roles roleData = rolesRepository.findById(rolesPermissionRequest.getRoleId()).orElse(null);
        if(rolesPermissionRequest.getRoleId().isEmpty() || roleData == null) throw  new ResourceNotFoundExeception("Role id not found");

        rolesPermissionRepository.deleteAllByRoleId(rolesPermissionRequest.getRoleId());
        List<RolesPermission> list = new LinkedList<>();
        rolesPermissionRequest.getPermissionIds().forEach(data -> {
            String unId = null;
            try {
                unId = HealthCareUtils.createUniqueId(rolesPermissionRequest.getRoleName() + new Date() + UUID.randomUUID());
            } catch (Exception e) {
                log.error(e.getMessage());
            }
            RolesPermission rolesPermission = new RolesPermission();
            rolesPermission.setId(unId);
            rolesPermission.setRole(roleData);
            Permission per = new Permission();
            per.setId(data);
            rolesPermission.setOrganisationFeaturePermission(organisationFeaturePermissionRepository.findById(data).get());
            rolesPermission.setStatus(true);
            list.add(rolesPermission);
        });
        this.rolesPermissionRepository.saveAll(list);
        return "Successfully Updated Role Permissions";
    }

    @Override
    public List<ModuleFeatureDto> getAllPermissionOfUser(String id, String organisationId, String branchId) {
        Optional<User> currentUser = this.userRepository.findByMobileNumberIgnoreCaseAndStatusTrue(id);
        if(currentUser.isEmpty()) throw  new ResourceNotFoundExeception("current user is not found");
        List<ModuleFeatureDto> userPermissionDtos = new ArrayList<>();
        List<OrganisationModule> modules = new ArrayList<>();
        if(branchId != null && organisationId != null && !branchId.isBlank()){
            modules =  branchModuleRepository.findAllByBranchId(branchId).stream().map(BranchModule::getModule).collect(Collectors.toList());
        }else if(organisationId != null){
            modules = organisationModuleRepository.findByOrganisationIdAndModuleTypeIn(organisationId, List.of(ModuleType.CONFIG, ModuleType.ORGANISATION_CONFIG,ModuleType.SERVICE, ModuleType.CORE));
        }
        modules.forEach(module -> {
            ModuleFeatureDto userPermissionDto = new ModuleFeatureDto();
            userPermissionDto.setDescription(module.getModule().getDescription());
            userPermissionDto.setLogo(module.getModule().getIcon());
            userPermissionDto.setId(module.getModule().getModuleId());
            userPermissionDto.setName(module.getModule().getName());
            userPermissionDto.setType("MODULE");
            List<OrganisationFeature> features = organisationFeatureRepository.findByOrganisationIdAndModuleModuleId(module.getOrganisation().getId(), module.getModule().getModuleId());
            List<FeaturePermissionDto> featureDtos = features.stream().map(this::convertFeatureToDTO).collect(Collectors.toList());


            featureDtos.forEach(feature -> feature.setPermissions(organisationFeaturePermissionRepository.findByFeaturesFeatureIdAndOrganisationId(feature.getId(), organisationId).stream().map(organisationFeaturePermission -> convertPermissionToDTO(organisationFeaturePermission.getPermission(), organisationFeaturePermission.getId())).collect(Collectors.toList())));

            userPermissionDto.setFeatures(featureDtos);
            userPermissionDtos.add(userPermissionDto);
        });
        return userPermissionDtos;
    }

    public FeaturePermissionDto convertFeatureToDTO(OrganisationFeature features){
          return FeaturePermissionDto.builder().id(features.getFeature().getFeatureId()).logo(features.getFeature().getLogo()).name(features.getFeature().getName()).type("FEATURE").build();
    }

    public PermissionDto convertPermissionToDTO(Permission permission, String id){
        return PermissionDto.builder().id(id).name(permission.getName()).type("PERMISSION").build();
    }

    @Override
    public List<Features> getAllFeatureByUser(Principal principal) {
        Optional<User> curentUser = this.userRepository.findByMobileNumberIgnoreCaseAndStatusTrue(principal.getName());
        if(curentUser.isPresent()) {
            User user = curentUser.get();
            List<UserRoles> allByUserId = this.userRolesRepository.findByUserId(user.getId());

            List<String> curentUserRoleid = allByUserId.stream().map(data -> data.getRole().getId()).collect(Collectors.toList());
            if (Boolean.FALSE.equals(this.rolesPermissionRepository.existsByOrganisationFeaturePermissionPermissionIdIn(curentUserRoleid))) {
                throw new ResourceNotFoundExeception("Features id not found");
            }

            List<Features> featuresList=new LinkedList<>();
            curentUserRoleid.forEach(data->{
                List<RolesPermission> allByRoleId = this.rolesPermissionRepository.findAllByRoleId(data);
                allByRoleId.forEach(permision->{
                    Features feature = permision.getOrganisationFeaturePermission().getFeatures();
                    featuresList.add(feature);
                });
            });
            return featuresList;
        }else{
            throw  new ResourceNotFoundExeception("current user is not found");
        }
    }

    @Override
    public RolesPermissionRequest getRoleById(String id) {
        Optional<Roles> role = this.rolesRepository.findById(id);
        if(role.isEmpty()) throw  new ResourceNotFoundExeception("Role not fount");
        RolesPermissionRequest request = new RolesPermissionRequest();
        request.setRoleName(role.get().getName());
        List<RolesPermission> rolesPermissions = rolesPermissionRepository.findAllByRoleId(role.get().getId());
        request.setPermissionIds(rolesPermissions.stream().map(rolesPermission -> rolesPermission.getOrganisationFeaturePermission().getId()).collect(Collectors.toList()));
        return request;
    }

    @Override
    public List<Roles> getAllRoles(BaseRequest baseRequest) {
        List<Roles> roles;
        if(ObjectUtils.isEmpty(baseRequest.getOrganisationId()) || ObjectUtils.isEmpty(baseRequest.getHospitalId())) {
            throw new ResourceNotFoundExeception("Please provide organisation Id and hospital Id");
        }

        roles = rolesRepository.findAllByBranchIdAndOrganisationIdAndNameNotIn(
                baseRequest.getHospitalId(),
                baseRequest.getOrganisationId(),
                List.of(RoleNameEnum.BRANCH_ADMIN.name())
        );

       return roles;
    }

    @Transactional
	@Override
	public String deleteRoleById(String roleId) {
        Optional<Roles> rolesOptional = this.rolesRepository.findById(roleId);
        if (rolesOptional.isEmpty()) throw new ResourceNotFoundExeception("role id not found");
        rolesPermissionRepository.deleteAllByRoleId(roleId);
        rolesRepository.deleteById(roleId);
        return "Successfully Deleted";
    }


}
