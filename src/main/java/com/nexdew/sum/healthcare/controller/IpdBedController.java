package com.nexdew.sum.healthcare.controller;

import com.nexdew.sum.healthcare.model.request.IpdBedRequest;
import com.nexdew.sum.healthcare.model.response.IpdBedHistoryResponse;
import com.nexdew.sum.healthcare.service.IIpdBedService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import com.nexdew.sum.healthcare.util.ApiResponse;

import javax.validation.Valid;
import java.util.List;

@RestController
@Slf4j
@RequestMapping("/roomTransfer")
@RequiredArgsConstructor
public class IpdBedController {

    private final IIpdBedService iIpdBedService;

    @PostMapping(value = "/create")
    public ResponseEntity<ApiResponse> transferBed(@RequestBody @Valid IpdBedRequest roomTransferRequest,
                                                   BindingResult result) throws Exception {
        log.info("Inserting or calling IpdBed method");
        String details = iIpdBedService.createOrSaveIpdBedDetails(roomTransferRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.CREATED, "Room Transfer Details", details), HttpStatus.OK);

    }

    @GetMapping("/bedHistory/{hospitalId}/{ipdId}")
    public ResponseEntity<ApiResponse> getBedHistoryIpd(@PathVariable String hospitalId, @PathVariable String ipdId) {
        log.info("get Ipd Bed History ");
        List<IpdBedHistoryResponse> getOpdDetailById = iIpdBedService.getBedHistoryByIpd(hospitalId, ipdId);

        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Bed History fetch successfully", getOpdDetailById), HttpStatus.CREATED);
    }


}
