package com.nexdew.sum.healthcare.controller;

import com.nexdew.sum.healthcare.model.request.CommonRequestParam;
import com.nexdew.sum.healthcare.model.request.CreateOrganisationRequest;
import com.nexdew.sum.healthcare.model.request.OrganisationRequest;
import com.nexdew.sum.healthcare.model.response.UserDropDownDTO;
import com.nexdew.sum.healthcare.service.IOrganisationService;
import com.nexdew.sum.healthcare.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.security.Principal;
import java.util.List;

@RestController
@Slf4j
@RequestMapping("/organisation")
@RequiredArgsConstructor
public class OrganizationController {

	private final IOrganisationService organisationService;

	@PostMapping(value = "/create")
	public ResponseEntity<ApiResponse> createOrganisation(
			@RequestBody @Valid CreateOrganisationRequest createOrganisationRequest, Principal principal) throws Exception {
		log.info("creating a new organisation");
		String currentUser = principal.getName();
		String organisationId = organisationService.createOrganisation(createOrganisationRequest, currentUser);
		return new ResponseEntity<>(
				new ApiResponse(HttpStatus.FOUND, "Organisation details added successfully", organisationId),
				HttpStatus.OK);
	}

	@PostMapping(value = "/organisation-module-assign")
	public ResponseEntity<ApiResponse> assignOrganisationModuleRoleAndPermission(
			@RequestBody @Valid OrganisationRequest organisationRequest, Principal principal) throws Exception {
		log.info("create a new organisation");
		String currentUser = principal.getName();
		String assignFeatureModuleRolePermission = organisationService.asignFeatureModuleRolePermission(organisationRequest,
				currentUser);
		return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Organisation modules added successfully",
				assignFeatureModuleRolePermission), HttpStatus.OK);
	}

	@PostMapping(value = "/allUser")
	public ResponseEntity<ApiResponse> getAllUserByOrganisation(@RequestBody @Valid CommonRequestParam baseRequest, Principal principal) {
		log.info("create a new organisation");
		List<UserDropDownDTO> allUserByOrganisation = this.organisationService.getAllUserByOrganisation(baseRequest,principal);
		return new ResponseEntity<>(
				new ApiResponse(HttpStatus.OK, "Organisation user fetched  successfully", allUserByOrganisation),
				HttpStatus.OK);
	}

	@GetMapping("/module/{organisationId}")
	public ResponseEntity<ApiResponse> getAllModuleByOrganisation (@PathVariable("organisationId") String organisationId) {
		log.info("Getting all modules of a organisation");
		return new ResponseEntity<>(
				new ApiResponse(HttpStatus.OK, "Organisation modules fetched  successfully", organisationService.getAllModuleByOrganisation(organisationId)),
				HttpStatus.OK);
	}



}
