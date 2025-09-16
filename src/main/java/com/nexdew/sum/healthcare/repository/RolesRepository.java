package com.nexdew.sum.healthcare.repository;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.nexdew.sum.healthcare.entity.Roles;

import java.util.List;

@Repository
public interface RolesRepository extends PagingAndSortingRepository<Roles, String> {
     List<Roles> findAllByOrganisationId(String id);

    List<Roles> findAllByOrganisationIdAndNameNotInAndBranchIdIsNull(String id, List<String> names);
    List<Roles> findAllByBranchIdAndOrganisationIdAndNameNotIn(String id, String orgId, List<String> names);
    List<Roles> findAllByOrganisationIdAndBranchIdAndStatus(String orgId,String hospId,Boolean status);
    @Modifying
    @Query("update Roles r set r.status = false where r.id=:roleId")
    int deleteRolesById(@Param("roleId") String roleId);
    Roles findByIdAndStatus(String id,Boolean status );
}
