package com.nexdew.sum.healthcare.controller;
import com.nexdew.sum.healthcare.model.request.IpdDocVisitGetRequest;
import com.nexdew.sum.healthcare.model.request.IpdDoctorVisitRequest;
import com.nexdew.sum.healthcare.model.response.IpdDoctorVisitResponse;
import com.nexdew.sum.healthcare.service.IIpdDoctorVisitService;
import com.nexdew.sum.healthcare.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/docVisit")
public class DoctorVisitController {
    private  final IIpdDoctorVisitService iIpdDoctorVisitService;

    @PostMapping(value = "/create")
    public ResponseEntity<ApiResponse>  saveIpdDoctorVisit(@RequestBody @Valid IpdDoctorVisitRequest ipdDoctorVisitRequest,
                                                   BindingResult result) throws Exception {
        log.info("Inserting or calling IpdBed method");
        String details = iIpdDoctorVisitService.saveIpdDoctorVisit(ipdDoctorVisitRequest,true,null);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.CREATED, "Ipd Doctor Visit Id", details), HttpStatus.OK);

    }


    @PutMapping(value = "/update/{docVisitId}")
    public ResponseEntity<ApiResponse> updateIpdDoctorVisit(@RequestBody @Valid IpdDoctorVisitRequest ipdDoctorVisitRequest, @PathVariable String docVisitId)
    {
        return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "Doctor Visit Details Updated", iIpdDoctorVisitService.saveIpdDoctorVisit(ipdDoctorVisitRequest,false,docVisitId)), HttpStatus.OK);
    }

    @DeleteMapping(value = "/delete/{id}")
    public ResponseEntity<ApiResponse> deleteById(@PathVariable String id) throws Exception {
        log.info("Delete TPA By ID");
        String delId = iIpdDoctorVisitService.deleteDocVisitById(id);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "Doctor Visit Details Deleted Successfully", delId), HttpStatus.OK);
    }

    @GetMapping(value = "/get/{id}")
    public ResponseEntity<ApiResponse> getDocVisitDetailById(@PathVariable String id) throws Exception {
        log.info("Get Doctor Visit  BY id");
        IpdDoctorVisitResponse doctorVisitResponse = iIpdDoctorVisitService.getDoctorVisitById(id);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Doctor Visit Fetched successfully", doctorVisitResponse), HttpStatus.CREATED);

    }

    @PostMapping(value = "/getList/{ipdId}")
    public ResponseEntity<ApiResponse> getAllDocVisitDetails(@PathVariable String ipdId) throws Exception {
        log.info("get list of doctor visit");
        List<IpdDoctorVisitResponse> listOfTpas = iIpdDoctorVisitService.getDoctorVisitListByIpdId(ipdId);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "list of Doctor Visit by Ipd", listOfTpas), HttpStatus.OK);

    }

    @PostMapping(value = "/get")
    public ResponseEntity<ApiResponse> getAllDocVisitDet(@RequestBody IpdDocVisitGetRequest baseRequest) throws Exception {
        log.info("get list of Doc Visits");
        Page<IpdDoctorVisitResponse> listOfDocVisits = iIpdDoctorVisitService.getAllByIpd(baseRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "list of Doc Visit By Ipd", listOfDocVisits), HttpStatus.OK);

    }
}
