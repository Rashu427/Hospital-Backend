package com.nexdew.sum.healthcare.controller;

import com.nexdew.sum.healthcare.model.dto.AppointmentSlot;
import com.nexdew.sum.healthcare.model.request.*;
import com.nexdew.sum.healthcare.model.response.DoctorDetailResponse;
import com.nexdew.sum.healthcare.model.response.DoctorDropDownDTO;
import com.nexdew.sum.healthcare.model.response.DoctorResponse;
import com.nexdew.sum.healthcare.service.IDoctorService;
import com.nexdew.sum.healthcare.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Date;
import java.util.List;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/doctor")
public class DoctorController {

	private final IDoctorService doctorService;
	@PostMapping(value = "/create")
	public ResponseEntity<ApiResponse> createDoctor(@RequestBody @Valid  CreateDoctorRequest createDoctorRequest,
			BindingResult result) throws Exception {
		log.info("create a new doctor");
		String doctorId = doctorService.createOrUpdateDoctorDoctor(createDoctorRequest,null,true);
		return new ResponseEntity<>(new ApiResponse(HttpStatus.CREATED, "doctor registered", doctorId), HttpStatus.OK);
	}

	@PostMapping(value = "/get")
	public ResponseEntity<ApiResponse> getAllDoctor(@RequestBody BaseRequest baseRequest) throws Exception {
		log.info("get list of doctors");
		Page<DoctorResponse> listOfDoctors = doctorService.getListOfDoctors(baseRequest);
		return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "list of doctors", listOfDoctors), HttpStatus.OK);
	}

	@GetMapping(value = "/{doctorId}")
	public ResponseEntity<ApiResponse> getDoctor(@PathVariable String doctorId) throws Exception {
		log.info("get doctor by id");
		DoctorDropDownDTO doctor= doctorService.getDoctorById(doctorId);
		return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Doctor Found", doctor), HttpStatus.OK);
	}

	@PutMapping(value = "/update/{doctorId}")
	public ResponseEntity<ApiResponse> updateDoctor(@RequestBody CreateDoctorRequest createDoctorRequest,@PathVariable String doctorId) throws Exception {
		log.info("update a doctor values");
		return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "doctor updated",  doctorService.createOrUpdateDoctorDoctor(createDoctorRequest,doctorId,false)), HttpStatus.OK);
	}

	@DeleteMapping(value="/{doctorId}")
	public ResponseEntity<ApiResponse> deleteDoctorById(@PathVariable String doctorId) throws Exception {
		log.info("Delete doctor by id");
		String deleteId= doctorService.deleteDoctorById(doctorId);
		return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "Doctor Deleted Successfully", deleteId), HttpStatus.OK);

	}

	/**
	 * @apiNote It will return the dropdown dto for doctor list
	 * @param requestParam
	 * @return List of doctors to populate the drop-down for doctor selection
	 * @throws Exception
	 */
	@PostMapping(value = "/getAllDoctor")
	public ResponseEntity<ApiResponse> getAllDoctor(@RequestBody CommonRequestParam requestParam) throws  Exception {
		log.info("get doctor list for drop-downs");

		return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "fetched all doctors for drop-down", doctorService.getAllDoctors(requestParam)), HttpStatus.OK);
	}

	@GetMapping(value = "/getFeeList/{doctorId}")
	public ResponseEntity<ApiResponse> getDoctorFee(@PathVariable String doctorId)  {
		return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "Doctor Fees Found.", doctorService.getDoctorFees(doctorId)), HttpStatus.OK);
	}

	@PostMapping(value = "createDoctorFee")
	public ResponseEntity<ApiResponse> createDoctorFee(@RequestBody @Valid DoctorFeeRequest doctorFeeRequest) {
		doctorService.createDoctorFee(doctorFeeRequest);
		return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "Doctor Fees Found.", null), HttpStatus.OK);
	}

	@PostMapping(value = "createDoctorSlots")
	public ResponseEntity<ApiResponse> createDoctorSlots(@RequestBody @Valid DoctorSlotRequest doctorSlotRequest) {
		List<String> ids=doctorService.createDoctorSlots(doctorSlotRequest);
		return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "Doctor Slots Created.", ids), HttpStatus.OK);
	}

	@PostMapping(value = "getAvailableSlots")
	public ResponseEntity<ApiResponse> getAvailableSlots(@RequestBody @Valid AvailableSlotRequest availableSlotRequest) {
		List<AppointmentSlot> ids = doctorService.getAvailableSlots(availableSlotRequest);
		return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "Doctor Slots Created.", ids), HttpStatus.OK);
	}

	@GetMapping(value = "/getAllSlot/{doctorId}")
	public ResponseEntity<ApiResponse> getAllSlotsOfDoctor(@PathVariable String doctorId) {
		return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "All Doctor Slots.", doctorService.getAllSlotsOfDoctor(doctorId)), HttpStatus.OK);
	}

	@GetMapping(value = "/getAllSlots/{doctorId}")
	public ResponseEntity<ApiResponse> getAllSlotOfDoctor(@PathVariable String doctorId)  {
		return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "All Doctor Slots.", doctorService.getAllSlotOfDoctor(doctorId)), HttpStatus.OK);
	}

	@DeleteMapping(value="/slot/{doctorId}/{slotId}")
	public ResponseEntity<ApiResponse> deleteSlot(@PathVariable String  doctorId,@PathVariable String  slotId) throws Exception {
		log.info("Deleting Slot for doctor "+ doctorId+" "+slotId);
		doctorService.deleteSlot(doctorId,slotId);
		return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "Slot deleted", slotId),
				HttpStatus.OK);
	}

	@GetMapping("/appointment/{appointmentId}")
	public ResponseEntity<ApiResponse> getAppointmentById(@PathVariable("appointmentId") String appointmentId){
		log.info("Get appointment for : "+ appointmentId);
		return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "Appointment", doctorService.getAppointmentById(appointmentId) ),
				HttpStatus.OK);
	}

	@GetMapping("/appointment/get")
	public ResponseEntity<ApiResponse> getAppointmentId(@RequestParam("hospitalId") String hospitalId, @RequestParam("date") @DateTimeFormat(pattern="yyyy-MM-dd") Date date){
		log.info("Get appointment number ");
		return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "Appointment number", doctorService.getAppointmentId(hospitalId, date)),
				HttpStatus.OK);
	}
	@GetMapping(value = "/full/{doctorId}")
	public ResponseEntity<ApiResponse> getDoctorWithCompleteDetails(@PathVariable String doctorId) throws Exception {
		log.info("get doctor by id");
		DoctorDetailResponse doctorWithCompleteDetails = doctorService.getDoctorWithCompleteDetails(doctorId);
		return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Doctor Found", doctorWithCompleteDetails), HttpStatus.OK);
	}

	@GetMapping(value = "/setDefault/{doctorId}")
	public ResponseEntity<ApiResponse> setDoctorAsDefaultForHospital(@PathVariable String doctorId) throws Exception {
		log.info("set doctor as default by id");
		doctorService.setAsDefault(doctorId);
		return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Doctor is set as default.", null), HttpStatus.OK);
	}

	@GetMapping(value = "/getDefault/{hospitalId}")
	public ResponseEntity<ApiResponse> getDefaultDoctor(@PathVariable String hospitalId) throws Exception {
		log.info("in get default doctor for hospital");
		DoctorDropDownDTO doctor = doctorService.getDefaultDoctor(hospitalId);
		return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Default doctor fetched successfully.", doctor), HttpStatus.OK);
	}


}
