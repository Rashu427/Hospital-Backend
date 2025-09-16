package com.nexdew.sum.healthcare.controller;
import com.nexdew.sum.healthcare.model.dto.IpdBill;
import com.nexdew.sum.healthcare.model.request.*;
import com.nexdew.sum.healthcare.model.response.*;
import com.nexdew.sum.healthcare.service.IIpdService;
import com.nexdew.sum.healthcare.util.ApiResponse;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.text.ParseException;
import java.util.Optional;

@RestController
@AllArgsConstructor
@RequestMapping(value = "/ipd")
@Slf4j
public class IpdController {

    private IIpdService ipdService;
    @PostMapping("/create")
    public ResponseEntity<ApiResponse> createOrUpdateIpd(@RequestBody @Valid IpdRequest ipdRequest) {
        return new ResponseEntity<>(new ApiResponse(HttpStatus.CREATED, "Created Ipd Successfully",
                ipdService.createOrUpdateIpd(ipdRequest,"")), HttpStatus.CREATED);
    }

    @PutMapping(value = "/update/{ipdId}")
    public ResponseEntity<ApiResponse> updateIpd(@RequestBody @Valid IpdRequest ipdRequest, @PathVariable String ipdId)  {
        return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "Ipd Updated Successfully", ipdService.createOrUpdateIpd(ipdRequest ,ipdId)), HttpStatus.OK);
    }

    @PostMapping("receipt/{ipdId}")
    public ResponseEntity<InputStreamResource> createReceipt(@PathVariable("ipdId") String ipdId) throws IOException, ParseException {
        ByteArrayInputStream stream = ipdService.createIPDReceiptPdf(ipdId);
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.set("Content-Disposition", "inline;file=test.pdf");
        return ResponseEntity
                .ok()
                .headers(httpHeaders)
                .contentType(MediaType.APPLICATION_PDF)
                .body(new InputStreamResource(stream));
    }

    @GetMapping("getMaxIpd/{hospitalId}")
    public ResponseEntity<ApiResponse> getMaxIpd(@PathVariable("hospitalId") String id)
    {
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Ipd Number", ipdService.getMaxIpdNumber(id)), HttpStatus.OK);
    }

    @PostMapping(value = "/get")
    public ResponseEntity<ApiResponse> getAppointmentForDashboard(@RequestBody IpdFindRequest baseRequest) throws Exception {
        log.info("get Ipd Details by hospital id");
        Page<IpdDetailResponse> ipdDetailResponse = ipdService.getIpdDetails(baseRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Ipd Details by Hospital", ipdDetailResponse), HttpStatus.OK);
    }

    @GetMapping("getAll/{ipdId}")
    public ResponseEntity<ApiResponse> getIpdById(@PathVariable String ipdId) {
        log.info("get All Ipd Details by id");
        IpdResponseDetails getIpdDetailById = ipdService.getAllByIpdId(ipdId);

        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Ipd Details fetch successfully", getIpdDetailById), HttpStatus.CREATED);
    }

    @GetMapping(value = "/discharge/{ipdDetailId}")
    public ResponseEntity<ApiResponse> getDischargeAmount(@PathVariable("ipdDetailId") String ipdDetailId){
        return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "Total Discharge Amount", ipdService.calculateTotalBillForIpd(ipdDetailId)), HttpStatus.OK);
    }

    @GetMapping("label/{ipdId}")
    public ResponseEntity<InputStreamResource> createLabel(@PathVariable("ipdId") String ipdId) throws IOException, ParseException {
        ByteArrayInputStream stream = ipdService.createLabelPdf(ipdId);
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.set("Content-Disposition", "inline;file=ipdConsent.pdf");
        return ResponseEntity
                .ok()
                .headers(httpHeaders)
                .contentType(MediaType.APPLICATION_PDF)
                .body(new InputStreamResource(stream));
    }

    @GetMapping("get/{ipdId}")
    public ResponseEntity<ApiResponse> getIpdDetail(@PathVariable("ipdId") String ipdId) throws Exception {
        log.info("get IPD detail");
        IpdResponse getIpdResponse = ipdService.getIpdResponse(ipdId);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Ipd Details fetch successfully", getIpdResponse), HttpStatus.CREATED);
    }

    @PostMapping("/deposit/advance")
    public ResponseEntity<ApiResponse> depositAdvance(@RequestBody @Valid IpdAdvanceDepositRequest ipdAdvanceDepositRequest) {
        log.info("Deposit Advance For IPD: " + ipdAdvanceDepositRequest.getIpdNumber());
        String orderId = ipdService.depositAdvance(ipdAdvanceDepositRequest);

        return new ResponseEntity<>(new ApiResponse(HttpStatus.CREATED, "Advance deposited successfully!", orderId), HttpStatus.CREATED);
    }

    @GetMapping("/bill/estimate/{id}")
    public ResponseEntity<ApiResponse> getEstimateBilling(
            @PathVariable String id,
            @RequestParam("startDate") Optional<String> startDate,
            @RequestParam("endDate") Optional<String> endDate
    ) {
        log.info("Fetch Estimate bill");
        BillEstimateResponse billEstimateResponse = ipdService.getEstimateBill(id, startDate, endDate);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Bill estimation generated successfully!", billEstimateResponse), HttpStatus.OK);
    }

    @PostMapping(value = "/getAllTPA")
    public ResponseEntity<ApiResponse> getAllTPA(@RequestBody CommonRequestParam requestParam) throws  Exception {
        log.info("get TPA list for drop-downs");

        return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "fetched all TPA for drop-down", ipdService.getAllTPA(requestParam)), HttpStatus.OK);
    }

    @GetMapping(value = "/get/services/{id}")
    public ResponseEntity<ApiResponse> getAppliedServices(@PathVariable String id) {
        log.info("get All services for a IPD");
        BillEstimateResponse billEstimate = ipdService.getAllServices(id);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "All services fetched.", billEstimate), HttpStatus.OK);
    }
    @PostMapping(value = "/create/invoice")
    public ResponseEntity<ApiResponse> createInvoice(@RequestBody @Valid IpdBill ipdBill) {
        log.info("get All services for a IPD");
        String orderId = ipdService.createInvoice(ipdBill);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "Invoice Created Successfully..", orderId), HttpStatus.OK);
    }



}