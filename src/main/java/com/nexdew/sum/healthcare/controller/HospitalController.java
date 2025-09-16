package com.nexdew.sum.healthcare.controller;

import com.nexdew.sum.healthcare.entity.Branch;
import com.nexdew.sum.healthcare.entity.User;
import com.nexdew.sum.healthcare.model.dto.StaffDTO;
import com.nexdew.sum.healthcare.model.request.*;
import com.nexdew.sum.healthcare.model.response.HospitalResonse;
import com.nexdew.sum.healthcare.service.IHospitalService;
import com.nexdew.sum.healthcare.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@Slf4j
@RequestMapping("/hospital")
@RequiredArgsConstructor
public class HospitalController {
	private final IHospitalService hospitalService;
	@PostMapping(value = "/create")
	public ResponseEntity<ApiResponse> createHospital(@RequestBody @Valid CreateHospitalRequest createHospitalRequest) {
		log.info("create a new hospital");
		String hospitalId = hospitalService.createHospital(createHospitalRequest);
		return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Hospital details added successfully", hospitalId),
				HttpStatus.CREATED);
	}


	@PostMapping(value = "/update")
	public ResponseEntity<ApiResponse> updateHospital(@RequestBody CreateHospitalRequest createHospitalRequest) {
		log.info("Update hospital");
		String hospitalId = hospitalService.updateHospital(createHospitalRequest);
		return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Hospital details updated successfully", hospitalId),
				HttpStatus.CREATED);
	}

	@GetMapping(value = "/get/{hospitalId}")
	public ResponseEntity<ApiResponse> getHospitalById(@PathVariable String hospitalId) {
		log.info("get Hospital by id: " + hospitalId);
		HospitalResonse hospitalResonse = hospitalService.getHospitalById(hospitalId);
		return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "All hospital by organisation id ", hospitalResonse),
				HttpStatus.CREATED);
	}
	 
	@PostMapping("/getAllHospitalByOrganisationId")
	public ResponseEntity<ApiResponse> getAllHospitalByOrganisationId(@RequestBody BaseRequest baseRequest){
		log.info("get All Hospital by organisation id: " + baseRequest.getOrganisationId());
		Page<Branch> allHospitalByOrganisationId = hospitalService.getAllHospitalByOrganisationId(baseRequest);
		return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "All hospital by organisation id ", allHospitalByOrganisationId),
				HttpStatus.CREATED);
	}

	@PostMapping(value = "getAvailablePatientForHospital")
	public ResponseEntity<ApiResponse> getAvailablePatientForHospital(@RequestBody AvailablePatientDTO requestParam) {
		log.info("Get all patient register toa phone number");

		List<User> users = hospitalService.getAllUsersForHospitalByNameAndMobileNumber(requestParam);
		return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "All patient by hospital id ", users),
				HttpStatus.OK);
	}

	@DeleteMapping(value = "delete/{hospitalId}")
	public ResponseEntity<ApiResponse> deleteHospital(@PathVariable String hospitalId) {
		log.info("delete patient");

		hospitalService.deleteHospital(hospitalId);
		return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Delete Hospital By Id ", null),
				HttpStatus.OK);
	}

	@PostMapping("/createDiscountAuthority")
	public ResponseEntity<ApiResponse> createDiscountAuthorityType(@RequestBody @Valid DiscountAuthorityRequest discountAuthorityRequest) {
	log.info("Getting all discount authority of a hospital:"+ discountAuthorityRequest);
	return new ResponseEntity<>(
	new ApiResponse(HttpStatus.OK, "Discount Authority saved  successfully", hospitalService.createDiscountAuthority(discountAuthorityRequest)),
	HttpStatus.OK);
	}

	@GetMapping("/discountAuthority/{hospitalId}")
	public ResponseEntity<ApiResponse> getAllDiscountAuthorityType(@PathVariable("hospitalId") String hospitalId) {
	log.info("Getting all discount authority of a hospital");

	return new ResponseEntity<>(
	new ApiResponse(HttpStatus.OK, "Discount Types fetched  successfully", hospitalService.getAllDiscountAuthority(hospitalId)),
	HttpStatus.OK);
	}

	@DeleteMapping(value = "/discountAuthority/delete/{discountAuthorityId}")
	public ResponseEntity<ApiResponse> deleteDiscountAuthority(@PathVariable String discountAuthorityId) {
		log.info("delete patient");

		hospitalService.deleteDiscountAuthority(discountAuthorityId);
		return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Delete Discount Authority by id ", null),
				HttpStatus.OK);
	}

	@PutMapping("/discountAuthority/update")
	public ResponseEntity<ApiResponse> updateDiscountAuthorityType(@RequestBody @Valid DiscountAuthorityUpdateRequest discountAuthorityRequest) {
		log.info("Getting all discount authority of a hospital");
		hospitalService.updateDiscountAuthority(discountAuthorityRequest);
		return new ResponseEntity<>(
				new ApiResponse(HttpStatus.OK, "Discount Types updated successfully",null ),
				HttpStatus.OK);
	}

	@PostMapping("/expense")
	public ResponseEntity<ApiResponse> createExpense(@RequestBody @Valid SaveExpenseRequest saveExpenseRequest) {
		log.info("save the expense");
		hospitalService.createExpense(saveExpenseRequest);
		return new ResponseEntity<>(
				new ApiResponse(HttpStatus.OK, "Expense saved successfully..",null ),
				HttpStatus.OK);
	}

	@PostMapping("/expense/get")
	public ResponseEntity<ApiResponse> getExpense(@RequestBody ExpenseRequestDTO expenseRequestDTO) {
		log.info("save the expense");
		return new ResponseEntity<>(
				new ApiResponse(HttpStatus.OK, "Expense fetched successfully.", hospitalService.getExpense(expenseRequestDTO)),
				HttpStatus.OK);
	}

	@PutMapping("/expense")
	public ResponseEntity<ApiResponse> updateExpense(@RequestBody SaveExpenseRequest saveExpenseRequest) {
		log.info("update the expense");
		hospitalService.createExpense(saveExpenseRequest);
		return new ResponseEntity<>(
				new ApiResponse(HttpStatus.OK, "Expense fetched successfully.", null),
				HttpStatus.OK);
	}

	@GetMapping("/expense/{expenseId}")
	public ResponseEntity<ApiResponse> getExpenseById(@PathVariable String expenseId) {
		log.info("get expense by id");
		return new ResponseEntity<>(
				new ApiResponse(HttpStatus.OK, "Expense Fetched successfully.", hospitalService.getExpenseById(expenseId)),
				HttpStatus.OK);
	}

	@DeleteMapping("/expense/{expenseId}")
	public ResponseEntity<ApiResponse> deleteExpense(@PathVariable String expenseId) {
		log.info("delete the expense");
		hospitalService.deleteExpense(expenseId);
		return new ResponseEntity<>(
				new ApiResponse(HttpStatus.OK, "Expense deleted successfully.", null),
				HttpStatus.OK);
	}

	@PostMapping("/allUsers")
	public ResponseEntity<ApiResponse> getAllUserOfHospital(@RequestBody BaseRequest baseRequest) {
		log.info("delete the expense");
		List<StaffDTO> hospitalUsers =  hospitalService.getAllUsersByHospital(baseRequest);
		return new ResponseEntity<>(
				new ApiResponse(HttpStatus.OK, "Expense deleted successfully.", hospitalUsers),
				HttpStatus.OK);
	}

}