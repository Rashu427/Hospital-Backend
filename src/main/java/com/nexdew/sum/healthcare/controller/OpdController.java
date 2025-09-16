package com.nexdew.sum.healthcare.controller;

import com.nexdew.sum.healthcare.entity.Order;
import com.nexdew.sum.healthcare.model.dto.PatientServiceRecordDTO;
import com.nexdew.sum.healthcare.model.request.*;
import com.nexdew.sum.healthcare.model.response.OPDListResponse;
import com.nexdew.sum.healthcare.model.response.OpdDetailsResponse;
import com.nexdew.sum.healthcare.model.response.OrderDto;
import com.nexdew.sum.healthcare.service.IOpdService;
import com.nexdew.sum.healthcare.service.IPatientService;
import com.nexdew.sum.healthcare.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.text.ParseException;
import java.util.Date;
import java.util.List;

@Slf4j
@RequestMapping("/opd/")
@RestController
@RequiredArgsConstructor
public class OpdController {
    private final IOpdService opdService;
    private final IPatientService iPatientService;
    @PostMapping("create")
    public ResponseEntity<ApiResponse> createOpd(@RequestBody @Valid OpdRequest tblOpdRequest)
            throws Exception {
        log.info("create a new opd");
        return new ResponseEntity<>(new ApiResponse(HttpStatus.CREATED, "opd created successfully", this.opdService.addOpd(tblOpdRequest)),
                HttpStatus.CREATED);
    }

    @PostMapping("get")
    public ResponseEntity<ApiResponse> getAllOpdList(@RequestBody @Valid BaseRequest baseRequest) {
        log.info("get all opd List");
        Page<OPDListResponse> allOpdList = opdService.getAllOpdList(baseRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Opd Fetched successfully.", allOpdList),
                HttpStatus.OK);
    }

    @PostMapping("getAllServiceByOpdId")
    public ResponseEntity<ApiResponse> getAllServices(@RequestBody @Valid PatientActiveServiceRequest patientActiveServiceRequest) {
        log.info("get all services");
        List<PatientServiceRecordDTO> opdServicesList = iPatientService.getPatientServices(patientActiveServiceRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Opd Fetched successfully.", opdServicesList),
                HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getOpdById(@PathVariable String id) {
        log.info("get opd by id");
        OpdDetailsResponse getOpdDetailById = opdService.getOpdDetailById(id);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Opd fetch successfully", getOpdDetailById), HttpStatus.CREATED);
    }
    @GetMapping("getDoctor/{hospitalId}/{patientId}")
    public ResponseEntity<ApiResponse> getDoctorByPatient(@PathVariable String hospitalId, @PathVariable String patientId) {
        log.info("get doctor by Patient Last Opd");
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Doctor fetch successfully", opdService.getOpdDoctorByPatient(hospitalId,patientId)), HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteOpdById(@PathVariable String id) {
        log.info("delete opd by id");
        String opd = opdService.deleteOpdById(id);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "Opd deleted successfully", opd),
                HttpStatus.CREATED);
    }



    @PostMapping("receipt/{opdId}")
    public ResponseEntity<InputStreamResource> createReceipt(@PathVariable("opdId") String opdId) throws IOException, ParseException {
        ByteArrayInputStream stream = opdService.createOPDReceiptPdf(opdId);
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.set("Content-Disposition", "inline;file=test.pdf");
        return ResponseEntity
                .ok()
                .headers(httpHeaders)
                .contentType(MediaType.APPLICATION_PDF)
                .body(new InputStreamResource(stream));

    }



}
