package com.nexdew.sum.healthcare.service;

import com.nexdew.sum.healthcare.constants.PatientServiceType;
import com.nexdew.sum.healthcare.entity.Service;
import com.nexdew.sum.healthcare.model.request.BaseRequest;
import com.nexdew.sum.healthcare.model.request.CreateServiceRequest;
import com.nexdew.sum.healthcare.model.response.ServiceMasterResponse;

import java.util.List;

public interface IService {
    List<ServiceMasterResponse> getServiceByServiceType(String hospitalId, PatientServiceType serviceType);
    String createService(CreateServiceRequest serviceRequest);
    void deleteService(String serviceId);
    List<ServiceMasterResponse> getAllServices(BaseRequest baseRequest);
    List<ServiceMasterResponse> getAllDefaultServices(BaseRequest baseRequest);
    Service getServiceById(String serviceId);
}
