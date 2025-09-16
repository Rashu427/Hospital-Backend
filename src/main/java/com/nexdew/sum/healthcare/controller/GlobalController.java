package com.nexdew.sum.healthcare.controller;

import com.nexdew.sum.healthcare.service.GlobalService;
import com.nexdew.sum.healthcare.util.ApiResponse;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "global")
@AllArgsConstructor
public class GlobalController {

    private GlobalService globalService;

    @GetMapping("get/{enumName}")
    public ResponseEntity<ApiResponse> getAllEnumValues(@PathVariable("enumName") String enumName) {
        return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "Get enum values", globalService.getAllEnumValues(enumName)), HttpStatus.OK);
    }

}
