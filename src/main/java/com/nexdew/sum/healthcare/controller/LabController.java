package com.nexdew.sum.healthcare.controller;

import com.nexdew.sum.healthcare.model.request.GetLabItemRequest;
import com.nexdew.sum.healthcare.model.request.LabGetRequest;
import com.nexdew.sum.healthcare.model.request.LabItemRequestResponse;
import com.nexdew.sum.healthcare.model.request.LabRequest;
import com.nexdew.sum.healthcare.model.response.LabResponse;
import com.nexdew.sum.healthcare.service.ILabService;
import com.nexdew.sum.healthcare.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/lab")
@Slf4j
public class LabController {

    private final ILabService labService;

    /**
     *
     * @param labRequest
     * @return generated lab id
     *
     * @throws Exception
     */
    @PostMapping(value = "/create")
    public ResponseEntity<ApiResponse> createLab(@RequestBody @Valid LabRequest labRequest) throws Exception {
        log.info("Creating lab for hospital");
        String  labId = labService.createLab(labRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.CREATED, "Lab Created", labId),
                HttpStatus.CREATED);
    }


    @PostMapping(value = "/get")
    public ResponseEntity<ApiResponse> getAllLabs(@RequestBody LabGetRequest labGetRequest) throws Exception {
        log.info("get list of labs");
        Page<LabResponse> labResponses = labService.getAllLabs(labGetRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "list of labs", labResponses), HttpStatus.OK);
    }

    @GetMapping(value = "/get/{id}")
    public ResponseEntity<ApiResponse> getLabById(@PathVariable String id) {
        log.info("get lab by id");
        LabRequest lab = labService.getLabById(id);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "list of labs", lab), HttpStatus.OK);
    }

    @DeleteMapping(value="/delete/{labId}")
    public ResponseEntity<ApiResponse> deleteLab(@PathVariable  String  labId) throws Exception {
        log.info("Deleting lab for hospital "+ labId);
        labService.deleteLab(labId);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "Lab deleted", labId),
                HttpStatus.OK);
    }

    @PostMapping(value = "item/create")
    public ResponseEntity<ApiResponse> createLabItem(@Valid @RequestBody LabItemRequestResponse labItemRequestResponse) throws Exception {
        log.info("Create Lab Item");
        String labItemid = labService.createLabItem(labItemRequestResponse);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "Lab item create successfully.", labItemid), HttpStatus.OK);
    }

    @PostMapping(value = "item/update")
    public ResponseEntity<ApiResponse> updateLabItem(@Valid @RequestBody LabItemRequestResponse labItemRequestResponse) throws Exception {
        log.info("Update Lab Item");
        String labItemId = labService.createLabItem(labItemRequestResponse);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "Lab item updated successfully.", labItemId), HttpStatus.OK);
    }

    @GetMapping(value = "item/get/{labItemId}")
    public ResponseEntity<ApiResponse> getLabItemDetailsById(@PathVariable String labItemId) throws Exception {
        log.info("Get Lab Item by id");
        LabItemRequestResponse labItemRequestResponse = labService.getLabItemById(labItemId);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "Lab item fetched successfully.", labItemRequestResponse), HttpStatus.OK);
    }

    @PostMapping(value = "item/dropdown")
    public ResponseEntity<ApiResponse> getLabItemsDropDown(@Valid @RequestBody GetLabItemRequest getLabItemRequest) throws Exception {
        log.info("Get Lab Items Dropdown");
        List<LabItemRequestResponse> labItemRequestResponses = labService.getAllLabItemsDropDown(getLabItemRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "Lab items fetched successfully.", labItemRequestResponses), HttpStatus.OK);
    }

    @PostMapping(value = "item/get")
    public ResponseEntity<ApiResponse> getLabItems(@Valid @RequestBody GetLabItemRequest getLabItemRequest) throws Exception {
        log.info("Get Lab Items");
        Page<LabItemRequestResponse> labItemRequestResponses = labService.getAllLabItems(getLabItemRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "Lab items fetched successfully.", labItemRequestResponses), HttpStatus.OK);
    }

    @DeleteMapping(value = "item/delete/{labItemId}")
    public ResponseEntity<ApiResponse> deleteLabItems(@PathVariable String labItemId) throws Exception {
        log.info("Delete Lab Item");
        labService.deleteLabItem(labItemId);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "Lab item deleted successfully."), HttpStatus.OK);
    }

}
