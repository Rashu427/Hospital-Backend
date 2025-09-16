package com.nexdew.sum.healthcare.controller;

import com.nexdew.sum.healthcare.model.request.CreateTPARequest;
import com.nexdew.sum.healthcare.model.request.TpagetRequest;
import com.nexdew.sum.healthcare.model.response.TPAResponse;
import com.nexdew.sum.healthcare.service.ITPAService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.nexdew.sum.healthcare.util.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.data.domain.Page;

import javax.validation.Valid;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/tpa")
public class TPAController {

    private final ITPAService itpaService;

    @PostMapping(value = "/create")
    public ResponseEntity<ApiResponse> createTPA(@RequestBody @Valid CreateTPARequest createTPARequest,
                                                 BindingResult result) throws Exception {
        log.info("create a TPA");
        String tpaName = itpaService.createOrUpdateTPA(createTPARequest, null, true);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.CREATED, "TPA CREATED", tpaName), HttpStatus.OK);


    }

    @PutMapping(value = "/update/{tpaId}")
    public ResponseEntity<ApiResponse> updateTPA(@RequestBody @Valid CreateTPARequest createTPARequest, @PathVariable String tpaId)  {
        return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "TPA Updated", itpaService.createOrUpdateTPA(createTPARequest, tpaId, false)), HttpStatus.OK);
    }


    @DeleteMapping(value = "/delete/{tpaId}")
    public ResponseEntity<ApiResponse> deleteById(@PathVariable String tpaId) throws Exception {
        log.info("Delete TPA By ID");
        String delId = itpaService.deleteTpaById(tpaId);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "TPA Deleted Successfully", delId), HttpStatus.OK);
    }


    @GetMapping(value = "/get/{tpaId}")
    public ResponseEntity<ApiResponse> getTpaById(@PathVariable String tpaId) throws Exception {
        log.info("Get TPA  BY id");
        TPAResponse tpaResponse = itpaService.getTpaById(tpaId);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Tpa Fetch successfully", tpaResponse), HttpStatus.CREATED);


    }

    @PostMapping(value = "/get")
    public ResponseEntity<ApiResponse> getAllTpa(@RequestBody TpagetRequest baseRequest) throws Exception {
        log.info("get list of tpa");
        Page<TPAResponse> listOfTpas = itpaService.getAllTpas(baseRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "list of Tpa's", listOfTpas), HttpStatus.OK);

    }


}
