package com.nexdew.sum.healthcare.controller;

import com.nexdew.sum.healthcare.constants.PatientServiceType;
import com.nexdew.sum.healthcare.entity.Service;
import com.nexdew.sum.healthcare.model.request.BaseRequest;
import com.nexdew.sum.healthcare.model.request.CreateServiceRequest;
import com.nexdew.sum.healthcare.model.response.ServiceMasterResponse;
import com.nexdew.sum.healthcare.service.IService;
import com.nexdew.sum.healthcare.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/services/")
@RequiredArgsConstructor
@Slf4j
public class ServiceController {

    private  final IService service;

    /**
     *
     * @param createServiceRequest
     * @return
     * @throws Exception
     */
    @PostMapping(value = "/create")
    public ResponseEntity<ApiResponse> createService(@RequestBody  @Valid  CreateServiceRequest createServiceRequest) throws Exception {
        log.info("Creating service for hospital");
        String  serviceId = service.createService(createServiceRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.CREATED, "Service Created", serviceId),
                HttpStatus.CREATED);
    }


    /**
     *
     * @param baseRequest
     * @return
     * @throws Exception
     */
    @PostMapping(value = "/get")
    public ResponseEntity<ApiResponse> getAllServices(@RequestBody BaseRequest baseRequest) throws Exception {
        log.info("get list of services");
        List<ServiceMasterResponse> services = service.getAllServices(baseRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "list of services", services), HttpStatus.OK);
    }

    /**
     *
     * @param serviceType
     * @return
     * @throws Exception
     */
    @GetMapping(value = "/getByType/{hospitalId}/{serviceType}")
    public ResponseEntity<ApiResponse> getServiceByServiceType(@PathVariable("hospitalId") String hospitalId, @PathVariable("serviceType") PatientServiceType serviceType) throws Exception {
        log.info("Getting service by service type");
        List<ServiceMasterResponse> serviceMasterResponses = service.getServiceByServiceType(hospitalId, serviceType);
        if (serviceMasterResponses.isEmpty()) {
            return new ResponseEntity<>(new ApiResponse(HttpStatus.NO_CONTENT, "No service found", null),
                    HttpStatus.OK);
        }
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "List of services by type", serviceMasterResponses),
                HttpStatus.OK);
    }

    /**
     *
     * @param serviceId
     * @return
     * @throws Exception
     */
    @DeleteMapping(value="/delete/{serviceId}")
    public ResponseEntity<ApiResponse> deleteService(@PathVariable   String  serviceId) throws Exception {
        log.info("Deleting service for hospital "+ serviceId);
        service.deleteService(serviceId);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "Service deleted", serviceId),
                HttpStatus.OK);
    }

    /**
     *
     * @param baseRequest
     * @return
     * @throws Exception
     */
    @PostMapping(value = "/default")
    public ResponseEntity<ApiResponse> getAllDefaultServices(@RequestBody BaseRequest baseRequest) throws Exception {
        log.info("get list of services");
        List<ServiceMasterResponse> services = service.getAllDefaultServices(baseRequest);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.FOUND, "list of services", services), HttpStatus.OK);
    }

    @GetMapping("/get/{serviceId}")
    public ResponseEntity<ApiResponse> getServiceById(@PathVariable String serviceId) throws Exception {
        log.info("get service by id");
        Service serviceMaster = service.getServiceById(serviceId);
        return new ResponseEntity<>(new ApiResponse(HttpStatus.OK, "ServiceFetched", serviceMaster), HttpStatus.OK);
    }
}
