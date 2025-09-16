package com.nexdew.sum.healthcare.controller;

import com.nexdew.sum.healthcare.service.DocumentService;
import lombok.AllArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;


@AllArgsConstructor
@RestController
@RequestMapping(value = "document")
public class DocumentController {

    private final DocumentService documentService;

    private  static  final  String CONTENTDISPOSITION ="Content-Disposition";

    @GetMapping("ipd/consent/{ipdId}")
    public ResponseEntity<InputStreamResource> createConsentDynamic(@PathVariable("ipdId") String ipdId)  {
        ByteArrayInputStream stream = documentService.createIpdConsentPdf(ipdId);
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.set(CONTENTDISPOSITION, "inline;file=ipdConsent.pdf");
        return ResponseEntity
                .ok()
                .headers(httpHeaders)
                .contentType(MediaType.APPLICATION_PDF)
                .body(new InputStreamResource(stream));

    }

    @PostMapping("ipd/clearance/{ipdDetailId}")
    public ResponseEntity<InputStreamResource> createClearanceReport(@PathVariable("ipdDetailId") String ipdId)  {
        ByteArrayInputStream stream = documentService.createIpdClearancePdf(ipdId);
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.set(CONTENTDISPOSITION, "inline;file=ipdClearance.pdf");
        return ResponseEntity
                .ok()
                .headers(httpHeaders)
                .contentType(MediaType.APPLICATION_PDF)
                .body(new InputStreamResource(stream));

    }

    @PostMapping("ipd/receipt/{ipdDetailId}")
    public ResponseEntity<InputStreamResource> createReceipt(@PathVariable("ipdDetailId") String ipdId)  {
        ByteArrayInputStream stream = documentService.createIPDReceiptPdf(ipdId);
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.set(CONTENTDISPOSITION, "inline;file=test.pdf");
        return ResponseEntity
                .ok()
                .headers(httpHeaders)
                .contentType(MediaType.APPLICATION_PDF)
                .body(new InputStreamResource(stream));

    }




}
