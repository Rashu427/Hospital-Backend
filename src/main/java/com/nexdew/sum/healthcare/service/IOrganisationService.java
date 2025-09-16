package com.nexdew.sum.healthcare.service;

import com.nexdew.sum.healthcare.entity.OrganisationModule;
import com.nexdew.sum.healthcare.model.request.CommonRequestParam;
import com.nexdew.sum.healthcare.model.request.CreateOrganisationRequest;
import com.nexdew.sum.healthcare.model.request.OrganisationRequest;
import com.nexdew.sum.healthcare.model.response.UserDropDownDTO;

import java.security.NoSuchAlgorithmException;
import java.security.Principal;
import java.util.List;

public interface IOrganisationService {
     String createOrganisation(CreateOrganisationRequest createOrganisationRequest, String currenUser) throws NoSuchAlgorithmException;
     List<UserDropDownDTO> getAllUserByOrganisation(CommonRequestParam commonRequestParam, Principal principal);
     String asignFeatureModuleRolePermission(OrganisationRequest organisationRequest,String currentUser);

    List<OrganisationModule> getAllModuleByOrganisation(String organisationId);
}
