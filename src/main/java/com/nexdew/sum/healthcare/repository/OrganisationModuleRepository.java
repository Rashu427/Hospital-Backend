package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.constants.ModuleType;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

import com.nexdew.sum.healthcare.entity.OrganisationModule;

import java.util.List;

@Repository
public interface OrganisationModuleRepository extends PagingAndSortingRepository<OrganisationModule, String>{
    List<OrganisationModule> findByOrganisationIdAndModuleType(String organisationId, ModuleType type);

    List<OrganisationModule> findByOrganisationIdAndIdIn(String organisationId, List<String> ids);

    List<OrganisationModule> findByOrganisationIdAndModuleTypeIn(String organisationId, List<ModuleType> types);

    List<OrganisationModule> findByOrganisationId(String organisationId);
}
