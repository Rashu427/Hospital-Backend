package com.nexdew.sum.healthcare.controller;

import com.nexdew.sum.healthcare.constants.PreferenceReportType;
import com.nexdew.sum.healthcare.model.request.CreateCategoryRequest;
import com.nexdew.sum.healthcare.model.request.CreateDoctorRequest;
import com.nexdew.sum.healthcare.model.request.ReportPreferenceRequest;
import com.nexdew.sum.healthcare.model.response.DoctorDropDownDTO;
import com.nexdew.sum.healthcare.model.response.ReportPreferenceResponse;
import com.nexdew.sum.healthcare.service.ReportPreferenceService;
import com.nexdew.sum.healthcare.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/hospital/preference")
@Slf4j
public class HospitalPreferencesController {

    private  final ReportPreferenceService reportPreferenceService;

    @PostMapping(value = "/report/create")
    public ResponseEntity<ApiResponse> createReportPreference(@RequestBody @Valid ReportPreferenceRequest reportPreferenceRequest) throws Exception {
        log.info("create a Report Preference");
        String categoryId = reportPreferenceService.saveReportPreference(reportPreferenceRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Preference saved successfully", categoryId),
                HttpStatus.CREATED);
    }

    @PutMapping(value = "/report/update")
    public ResponseEntity<ApiResponse> updateDoctor(@RequestBody ReportPreferenceRequest reportPreferenceRequest) throws Exception {
        log.info("update a report preference");
        return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "Report Preference updated",  reportPreferenceService.updateReportPreference(reportPreferenceRequest)), HttpStatus.OK);
    }

    @DeleteMapping(value="/report/delete/{id}")
    public ResponseEntity<ApiResponse> deleteReportPreference(@PathVariable UUID id) throws Exception {
        log.info("Delete  Report Preference");
        reportPreferenceService.deleteReportPreference(id);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "Report Preference deleted", id),
               HttpStatus.OK);
    }

    @GetMapping(value = "/report/get/{id}")
    public ResponseEntity<ApiResponse> getDoctor(@PathVariable UUID id) throws Exception {
        log.info("get details by id");
        ReportPreferenceResponse reportPreferenceResponse= reportPreferenceService.getById(id);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Report Preference Details", reportPreferenceResponse), HttpStatus.OK);
    }

    @GetMapping(value = "/report/{hospitalId}/{preferenceReportType}")
    public ResponseEntity<ApiResponse> getReportPreferenceByType(@PathVariable("hospitalId") String hospitalId, @PathVariable("preferenceReportType") PreferenceReportType preferenceReportType) throws Exception {
        log.info("get details by id");
        ReportPreferenceResponse reportPreferenceResponse = reportPreferenceService.getByType(hospitalId, preferenceReportType);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Report Preference Details", reportPreferenceResponse), HttpStatus.OK);
    }



}
