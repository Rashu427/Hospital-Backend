package com.nexdew.sum.healthcare.controller;


import com.nexdew.sum.healthcare.entity.ControlUnit;
import com.nexdew.sum.healthcare.entity.Features;
import com.nexdew.sum.healthcare.entity.MedicineMaster;
import com.nexdew.sum.healthcare.entity.Module;
import com.nexdew.sum.healthcare.model.request.*;
import com.nexdew.sum.healthcare.model.response.MedicineResponse;
import com.nexdew.sum.healthcare.service.IMasterService;
import com.nexdew.sum.healthcare.util.ApiResponse;
import com.nexdew.sum.healthcare.util.CsvUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/master/")
@Slf4j
@RequiredArgsConstructor
public class MasterController {

	private final IMasterService iMasterService;

	@GetMapping("modules")
	public ResponseEntity<ApiResponse> getAllModules() {
		log.info("Inside Get Module API" + LocalDateTime.now());
		 List<Module> allModules = iMasterService.getAllModules();
		return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Modules fetched successfully", allModules),
				HttpStatus.CREATED);
	}

	@PostMapping("create")
	public ResponseEntity<ApiResponse> createMasterData(@RequestBody MasterRequest masterRequest){
		log.info("Inside Creation of Master Data" + LocalDateTime.now());
		String message = iMasterService.createMasterData(masterRequest);
		return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, message),
				HttpStatus.CREATED);
	}

	@PostMapping("modules")
	public ResponseEntity<ApiResponse> createModules(@RequestBody MasterRequest moduleRequest){
		log.info("Inside Creation of Module" + LocalDateTime.now());
		String message = iMasterService.createModule(moduleRequest);
		return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, message),
				HttpStatus.CREATED);
	}

	@PostMapping("features")
	public ResponseEntity<ApiResponse> createFeatures(@RequestBody MasterRequest moduleRequest){
		log.info("Inside Creation of feature" + LocalDateTime.now());
		String message = iMasterService.createFeature(moduleRequest);
		return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, message),
				HttpStatus.CREATED);
	}

	@PostMapping("permissions")
	public ResponseEntity<ApiResponse> createPermission(@RequestBody MasterRequest moduleRequest){
		log.info("Inside Creation of Module" + LocalDateTime.now());
		String message = iMasterService.createPermission(moduleRequest);
		return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, message),
				HttpStatus.CREATED);
	}

	@PostMapping("modules/getAllFeaturesGroupByModules")
	public ResponseEntity<ApiResponse> getAllFeatureGroupByModule(){
		log.info("Inside Get All Features By Module " + LocalDateTime.now());
		Map<String, List<Features>> moduleListMap = iMasterService.getFeaturesGroupByModules();
		return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Feature fetched successfully group by modules", moduleListMap),
				HttpStatus.CREATED);
	}

	@PostMapping("getFeatureByModule/{moduleId}")
	public ResponseEntity<ApiResponse> getFeatureByModule(@PathVariable String moduleId) {
		log.info("Inside Get getFeatureByModule API " + LocalDateTime.now());
		List<Features> features = iMasterService.getFeatureByModule(moduleId);
		return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Features fetched successfully", features),
				HttpStatus.CREATED);
	}

	@GetMapping(value = "controlUnits")
	public ResponseEntity<ApiResponse> getAllControlUnits(@RequestParam("hospitalId") String hospitalId ) {
		log.info("Inside Get AllControlUnits API " + LocalDateTime.now());
		List<ControlUnit> controlUnit = iMasterService.getAllControlUnits(hospitalId);
		return new ResponseEntity<>(
				new ApiResponse(HttpStatus.FOUND, "Control Units fetched successfully", controlUnit),
				HttpStatus.CREATED);
	}

	@PostMapping("controlUnits/{id}")
	public ResponseEntity<ApiResponse> getControlUnitsById(@PathVariable String id) {
		log.info("Inside Get getFeatureByModule API " + LocalDateTime.now());
		ControlUnit controlUnit = iMasterService.getControlUnitsById(id);
		return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Control Unit fetched successfully", controlUnit),
				HttpStatus.CREATED);
	}

	@PostMapping("createControlUnit")
	public ResponseEntity<ApiResponse> createControlUnits(
			@RequestBody CreateControlUnitRequest createControlUnitRequest) throws Exception {
		log.info("Create a new Control Unit " + LocalDateTime.now());
		String controlUnitId = iMasterService.addControlUnit(createControlUnitRequest);
		return new ResponseEntity<>(new ApiResponse(HttpStatus.CREATED, "Control Unit added successfully", controlUnitId),
				HttpStatus.CREATED);
	}

	@PostMapping("/medicines/create")
	public ResponseEntity<ApiResponse> createMedMaster(
			@RequestBody MedicineMasterRequest medMasterRequest) throws Exception {
		log.info("Create a Medicine Master " + LocalDateTime.now());
		iMasterService.addMedicineMaster(medMasterRequest);
		return new ResponseEntity<>(new ApiResponse(HttpStatus.CREATED, "Medicine added successfully"),
				HttpStatus.CREATED);
	}

	@PostMapping("medicines/update")
	public ResponseEntity<ApiResponse> updateMedMaster(
			@RequestBody MedicineMasterRequest medMasterRequest) throws Exception {
		log.info("Update a Medicine Master " + LocalDateTime.now());
		iMasterService.updateMedicineMaster(medMasterRequest);
		return new ResponseEntity<>(new ApiResponse(HttpStatus.CREATED, "Medicine update successfully"),
				HttpStatus.CREATED);
	}

	@GetMapping("/medicine/list/{hospitalId}")
	public ResponseEntity<ApiResponse> getAllMedicines(@PathVariable String hospitalId) {
		log.info("get Med List " + LocalDateTime.now());
		List<MedicineMaster> medicineMasters = iMasterService.getAllMedicineList(hospitalId);
		return new ResponseEntity<>(
				new ApiResponse(HttpStatus.FOUND, "Medicines Fetched Successfully", medicineMasters),
				HttpStatus.CREATED);
	}

	@PostMapping(value = "/medicine/paginate/list")
	public ResponseEntity<ApiResponse> getAllMedList(@RequestBody MedicineSearchRequest baseRequest) throws Exception {
		log.info("get list of medicines");
		Page<MedicineResponse> listOfMedicines = iMasterService.getListOfMedicines(baseRequest);
		return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "list of medicines", listOfMedicines), HttpStatus.OK);
	}

	@GetMapping(value = "medicine/get/{medicineId}")
	public ResponseEntity<ApiResponse> getMedicine(@PathVariable("medicineId") UUID medicineId) {
		log.info("Get Medicine " + LocalDateTime.now());
		return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "Medicine fetched successfully.", iMasterService.getMedicineMasterById(medicineId)),
				HttpStatus.OK);
	}

	@DeleteMapping("medicines/delete/{medicineId}")
	public ResponseEntity<ApiResponse> deleteMedMaster(@PathVariable("medicineId") UUID medicineId) {
		log.info("Delete Medicine " + LocalDateTime.now());
		iMasterService.deleteMedicineMaster(medicineId);
		return new ResponseEntity<>(new ApiResponse(HttpStatus.CREATED, "Medicine delete successfully"),
				HttpStatus.CREATED);
	}

	@GetMapping(value = "getControlUnitByType/{type}")
	public ResponseEntity<ApiResponse> getControlUnitByType(@PathVariable String type, @RequestParam("hospitalId") String hospitalId) throws Exception {
		log.info("get control unit by type " + LocalDateTime.now());
		List<ControlUnit> controlUnitList = iMasterService.getControlListByType(type, hospitalId);
		return new ResponseEntity<>(new ApiResponse(HttpStatus.CREATED, "Control Unit added successfully", controlUnitList),
				HttpStatus.CREATED);
	}

	@DeleteMapping(value = "controlUnit/delete/{controlUnitId}")
	public ResponseEntity<ApiResponse> deleteControlUnit(@PathVariable String controlUnitId) throws Exception {
		log.info("delete control unit by id " + LocalDateTime.now());
		iMasterService.deleteControlUnit(controlUnitId);
		return new ResponseEntity<>(new ApiResponse(HttpStatus.CREATED, "Control Unit deleted successfully.", null),
				HttpStatus.OK);
	}

	@PutMapping(value = "controlUnit/update")
	public ResponseEntity<ApiResponse> updateControlUnit(@RequestBody ControlUnitRequestDTO controlUnit) throws Exception {
		log.info("delete control unit by id " + LocalDateTime.now());
		iMasterService.updateControlUnit(controlUnit);
		return new ResponseEntity<>(new ApiResponse(HttpStatus.CREATED, "Control Unit updated successfully.", null),
				HttpStatus.OK);
	}

	@PostMapping("/upload")
	public ResponseEntity<ApiResponse> uploadFile(@RequestParam("file") MultipartFile file, @RequestPart("hospitalId") String hospitalId) {
		String message = "";

		if (CsvUtils.hasCSVFormat(file)) {
			try {
				iMasterService.saveFromCSV(file, hospitalId);
				message = "Uploaded the file successfully: " + file.getOriginalFilename();
				return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse(HttpStatus.OK, message));
			} catch (Exception e) {
				message = "Could not upload the file: " + file.getOriginalFilename() + "!";
				return ResponseEntity.status(HttpStatus.EXPECTATION_FAILED).body(new ApiResponse(HttpStatus.BAD_GATEWAY, message));
			}
		}

		message = "Please upload a csv file!";
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(HttpStatus.BAD_GATEWAY, message));
	}

	@PostMapping("/uploadService")
	public ResponseEntity<ApiResponse> uploadFileService(@RequestParam("file") MultipartFile file, @RequestPart("hospitalId") String hospitalId,@RequestPart("organisationId") String organisationId) {
		String message = "";

		if (CsvUtils.hasCSVFormat(file)) {
			try {
				iMasterService.saveFromCSVService(file, hospitalId,organisationId);
				message = "Uploaded the file successfully: " + file.getOriginalFilename();
				return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse(HttpStatus.OK, message));
			} catch (Exception e) {
				message = "Could not upload the file: " + file.getOriginalFilename() + "!";
				return ResponseEntity.status(HttpStatus.EXPECTATION_FAILED).body(new ApiResponse(HttpStatus.BAD_GATEWAY, message));
			}
		}

		message = "Please upload a csv file!";
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse(HttpStatus.BAD_GATEWAY, message));
	}


}
