package com.nexdew.sum.healthcare.repository;


import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

import com.nexdew.sum.healthcare.entity.OrganisationFeature;

import java.util.List;

@Repository
public interface OrganisationFeatureRepository extends PagingAndSortingRepository<OrganisationFeature, String> {

    List<OrganisationFeature> findByOrganisationIdAndModuleModuleId(String orgId, String moduleId);

    List<OrganisationFeature> findByOrganisationIdAndModuleModuleIdIn(String orgId, List<String> moduleId);
}
