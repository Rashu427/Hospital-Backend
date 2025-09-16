package com.nexdew.sum.healthcare.repository;

import org.springframework.data.repository.PagingAndSortingRepository;

import com.nexdew.sum.healthcare.entity.RolesPermission;

import java.util.List;
import java.util.Optional;


public interface RolesPermissionRepository  extends PagingAndSortingRepository<RolesPermission, String>{



    public Boolean existsByOrganisationFeaturePermissionPermissionIdIn(List<String> id);

    Optional<Boolean> deleteAllByRoleId(String id);
    public Boolean existsByRoleIdIn(List<String> id);
    List<RolesPermission> findAllByRoleId(String id);
    List<RolesPermission> findAllByRoleIdInAndStatus(List<String> rolesIds, boolean b);
}
