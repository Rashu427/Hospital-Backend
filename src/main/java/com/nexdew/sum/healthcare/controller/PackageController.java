package com.nexdew.sum.healthcare.controller;

import com.nexdew.sum.healthcare.model.request.BaseRequest;
import com.nexdew.sum.healthcare.model.request.CreatePackageRequest;
import com.nexdew.sum.healthcare.service.IPackageService;
import com.nexdew.sum.healthcare.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/package")
public class PackageController {

    private final IPackageService packageService;

    @PostMapping
    public ResponseEntity<ApiResponse> savePackage(@RequestBody CreatePackageRequest createPackageRequest) {
        log.info("save the package");
        packageService.savePackage(createPackageRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Package created successfully.", null),
                HttpStatus.OK);
    }

    @PostMapping("/get")
    public ResponseEntity<ApiResponse> getPackages(@RequestBody BaseRequest baseRequest) {
        log.info("save the package");
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "Package fetched successfully.", packageService.getPackages(baseRequest)),
                HttpStatus.OK);
    }
}
