package com.nexdew.sum.healthcare.controller;

import com.nexdew.sum.healthcare.entity.Order;
import com.nexdew.sum.healthcare.model.request.*;
import com.nexdew.sum.healthcare.model.response.*;
import com.nexdew.sum.healthcare.service.IPatientService;
import com.nexdew.sum.healthcare.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.SchedulerException;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/patient")
public class PatientController {

    private final IPatientService patientService;

    @PostMapping("/get")
    public  ResponseEntity<ApiResponse> getPatientForHospital(@RequestBody BaseRequest patientRequest) {
        log.info("get patient for hospital: " + patientRequest.getHospitalId());
        Page<PatientResponse> patients = patientService.getAllPatients(patientRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Patient Details for hospital", patients),
                HttpStatus.OK);
    }

    @GetMapping("/get/dropdown")
    public  ResponseEntity<ApiResponse> getPatientForHospitalForDropdown(@RequestParam("hospitalId") String hospitalId) {
        log.info("get patient for hospital for dropdown: " + hospitalId);
        List<PatientDropdownResponse> patients = patientService.getPatientForHospital(hospitalId);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Patient Details for hospital", patients),
                HttpStatus.OK);
    }

    @GetMapping("/get/{id}")
    public  ResponseEntity<ApiResponse> getPatient(@PathVariable String id) {
        log.info("get patient with id: " + id);
        PatientResponse patient = patientService.getPatientById(id);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Patient Details", patient),
                HttpStatus.OK);
    }

    @PutMapping("update/{id}")
    public ResponseEntity<ApiResponse> updatePatient(@PathVariable() String id, @RequestBody @Valid PatientUpdateRequest patientUpdateRequest) {
        log.info("get patient with id: " + id);
        patientService.updatePatient(id, patientUpdateRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Patient updated successfully.", null),
                HttpStatus.OK);
    }


    @GetMapping("/getByUhid/{hospitalId}/{uhid}")
    public ResponseEntity<ApiResponse> getPatientByUhId(@PathVariable String hospitalId, @PathVariable String uhid) {
        log.info("get patient response by uhid");
        PatientResponse getOpdDetailById = patientService.getPatientByUhid(hospitalId, uhid);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Patient Details  By Uhid", getOpdDetailById), HttpStatus.CREATED);
    }


    @PostMapping("/appointment")
    public ResponseEntity<ApiResponse> createAppointmentForPatient(@RequestBody AppointmentRequest appointmentRequest) throws SchedulerException {
        log.info("Creating appointment for a patient and doctor");
        String appointmentId = patientService.createAppointmentForPatient(appointmentRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Appointment Created for a patient", appointmentId),
                HttpStatus.OK);
    }

    @PostMapping("/appointment/cancel")
    public ResponseEntity<ApiResponse> cancelAppointment(@RequestBody CancelAppointment cancelAppointment){
        log.info("Cancelling appointment for a patient and doctor");
        String appointmentId = patientService.cancelAppointment(cancelAppointment);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "cancel Appointment of Patient", appointmentId),
                HttpStatus.OK);
    }

    @PostMapping("/appointment/get")
    public ResponseEntity<ApiResponse> getAppointments(@RequestBody GetAppointmentRequest getAppointmentRequest){
        log.info("Getting appointment for a patient and doctor");
        Page<AppointmentResponse> appointmentResponses = patientService.getAppointments(getAppointmentRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "get All Appointments", appointmentResponses),
                HttpStatus.OK);
    }

    @PostMapping("/getByMobileNumber")
    public ResponseEntity<ApiResponse> getAllPatientByMobileNumber(@RequestBody @Valid PatientByMobileNumberRequest patientByMobileNumberRequest) {
        log.info("get all list of Patient by mobile number");
        List<PatientResponse> patientResponses = patientService.getAllPatientByMobileNumber(patientByMobileNumberRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "All Patient related to this mobile number", patientResponses),
                HttpStatus.OK);
    }

    @PostMapping("/addService")
    public  ResponseEntity<ApiResponse> addService(@RequestBody PatientService service)  {
        Order order = patientService.addPatientService(service);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.CREATED, "Patient Service created successfully", order.getId()),
                HttpStatus.CREATED);
    }
    @PostMapping("/updateService")
    public  ResponseEntity<ApiResponse> updateService(@RequestBody PatientService service)  {
        String data= patientService.updatePatientService(service);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.CREATED, "Patient Service updated successfully",data),
                HttpStatus.CREATED);

    }

}
