package com.nexdew.sum.healthcare.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.nexdew.sum.healthcare.entity.UserRoles;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRolesRepository extends JpaRepository<UserRoles,String>{
    List<UserRoles> findByUserId(String id);
    List<UserRoles> findByUserIdAndStatus(String id,Boolean status);

    Optional<Boolean> deleteAllByUserId(String userId);

    UserRoles findByRoleNameAndRoleBranchId(String roleName, String hospitalid);

    boolean existsByRoleOrganisationIdAndRoleNameAndUserId(String organisationId, String roleName, String userId);
}
