package com.nexdew.sum.healthcare.controller;

import com.nexdew.sum.healthcare.model.request.PatientDischargeRequest;

import com.nexdew.sum.healthcare.service.impl.PatientDischargeService;

import com.nexdew.sum.healthcare.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/patientDischarge")
public class PatientDischargeController {

    private final PatientDischargeService patientDischargeService;

    @PostMapping(value = "/create")
    public ResponseEntity<ApiResponse> createDischarge(@RequestBody @Valid PatientDischargeRequest patientDischargeRequest,
                                                  BindingResult result){
        String patientDischargeRequestId= patientDischargeService.saveDischarge(patientDischargeRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.CREATED, "Patient discharge created", patientDischargeRequestId), HttpStatus.CREATED);
    }

    @GetMapping(value = "/rollback/{ipdId}")
    public ResponseEntity<ApiResponse> activeDiscahrge(@PathVariable String ipdId){
        String patientDischargeRequestId= patientDischargeService.activeDischarge(ipdId);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.CREATED, "Patient discharge RollBack", patientDischargeRequestId), HttpStatus.CREATED);
    }
}
