package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.entity.Features;
import com.nexdew.sum.healthcare.entity.Organisation;
import com.nexdew.sum.healthcare.entity.OrganisationFeaturePermission;
import com.nexdew.sum.healthcare.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrganisationFeaturePermissionRepository extends JpaRepository<OrganisationFeaturePermission,String> {


    public boolean existsByFeaturesAndPermissionAndOrganisation(Features features, Permission permission, Organisation organisation);

    List<OrganisationFeaturePermission> findByFeaturesIn(List<Features> features);

    List<OrganisationFeaturePermission> findByFeaturesFeatureIdAndOrganisationId(String features, String organisation);

}
