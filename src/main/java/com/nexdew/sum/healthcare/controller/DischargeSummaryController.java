package com.nexdew.sum.healthcare.controller;

import com.nexdew.sum.healthcare.model.request.DischargeSummaryRequest;
import com.nexdew.sum.healthcare.service.DischargeSummaryService;
import com.nexdew.sum.healthcare.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/dischargeSummary")
@Slf4j
public class DischargeSummaryController {

    private final DischargeSummaryService dischargeSummaryService;

    @PostMapping("/save")
    public ResponseEntity<ApiResponse> saveDischargeSummary(
            @RequestBody DischargeSummaryRequest dischargeSummaryRequest) throws Exception {
        log.info("save discharge summary " + LocalDateTime.now());
        String summaryId = dischargeSummaryService.addDischargeSummary(dischargeSummaryRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.CREATED, "Summary saved successfully", summaryId),
                HttpStatus.CREATED);
    }


    @PostMapping("/update")
    public ResponseEntity<ApiResponse> updateDischargeSummary(
            @RequestBody DischargeSummaryRequest dischargeSummaryRequest) throws Exception {
        log.info("updatw discharge summary " + LocalDateTime.now());
        dischargeSummaryService.updateDischargeSummary(dischargeSummaryRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.CREATED, "Summary update successfully"),
                HttpStatus.CREATED);
    }


}
