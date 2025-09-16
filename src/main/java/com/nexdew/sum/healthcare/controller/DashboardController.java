package com.nexdew.sum.healthcare.controller;

import com.nexdew.sum.healthcare.model.request.BaseRequest;
import com.nexdew.sum.healthcare.model.response.DashboardCardResponse;
import com.nexdew.sum.healthcare.service.IDashboardService;
import com.nexdew.sum.healthcare.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping(value = "/dashboard")
public class DashboardController {

    private final IDashboardService iDashboardService;


    @PostMapping(value = "/getOpdCollectionForDashboard")
    public ResponseEntity<ApiResponse> getOpdCollectionForDashboard(@RequestBody BaseRequest baseRequest) throws Exception {
        log.info("get opd collection for dashboard");
        DashboardCardResponse opdCollection= iDashboardService.getOpdCollectionForDashboard(baseRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "OPD Collection", opdCollection), HttpStatus.OK);
    }

    @PostMapping(value = "/getAppointmentForDashboard")
    public ResponseEntity<ApiResponse> getAppointmentForDashboard(@RequestBody BaseRequest baseRequest) throws Exception {
        log.info("get appointment for dashboard");
        DashboardCardResponse opdCollection= iDashboardService.getAppointmentForDashboard(baseRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Appointment Count", opdCollection), HttpStatus.OK);
    }

    @PostMapping(value = "/getLabsForDashboard")
    public ResponseEntity<ApiResponse> getLabsForDashboard(@RequestBody BaseRequest baseRequest) throws Exception {
        log.info("get labs for dahsboard");
        DashboardCardResponse opdCollection= iDashboardService.getLabsForDashboard(baseRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Labs Count", opdCollection), HttpStatus.OK);
    }

    @PostMapping(value = "/getPatientAndDoctorCount")
    public ResponseEntity<ApiResponse> getPatientAndDoctorCount(@RequestBody BaseRequest baseRequest) throws Exception {
        log.info("get patient and doctor count");
        DashboardCardResponse opdCollection= iDashboardService.getPatientAndDoctorCount(baseRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Patient and Doctor Count", opdCollection), HttpStatus.OK);
    }

    @PostMapping(value = "/getExpenseCollectionForDashboard")
    public ResponseEntity<ApiResponse> getExpenseCollectionForDashboard(@RequestBody BaseRequest baseRequest) throws Exception {
        log.info("get expense collection for dashboard");
        DashboardCardResponse opdCollection= iDashboardService.getExpenseCollectionForDashboard(baseRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Expense Collection", opdCollection), HttpStatus.OK);
    }


    @PostMapping(value = "/getIPDCountForDashboard")
    public ResponseEntity<ApiResponse> getIPDCountForDashboard(@RequestBody BaseRequest baseRequest) throws Exception {
        log.info("get IPD count by id");
        DashboardCardResponse opdCollection= iDashboardService.getIPDCountForDashboard(baseRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Expense Collection", opdCollection), HttpStatus.OK);
    }

}
