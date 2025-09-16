package com.nexdew.sum.healthcare.service.impl;

import com.launchdarkly.shaded.com.google.common.base.Converter;
import com.nexdew.sum.healthcare.constants.PatientServiceType;
import com.nexdew.sum.healthcare.entity.Branch;
import com.nexdew.sum.healthcare.entity.Organisation;
import com.nexdew.sum.healthcare.entity.Service;
import com.nexdew.sum.healthcare.exception.EntityAlreadyExistsException;
import com.nexdew.sum.healthcare.exception.ResourceNotFoundExeception;
import com.nexdew.sum.healthcare.model.request.BaseRequest;
import com.nexdew.sum.healthcare.model.request.CreateServiceRequest;
import com.nexdew.sum.healthcare.model.response.ServiceMasterResponse;
import com.nexdew.sum.healthcare.repository.*;
import com.nexdew.sum.healthcare.service.IPackageService;
import com.nexdew.sum.healthcare.service.IService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@org.springframework.stereotype.Service
@RequiredArgsConstructor
@Slf4j
public class ServiceImpl implements IService {

    private final ServiceRepository serviceRepository;

    private final OrganisationRepository organisationRepository;

    private final BranchRepository hospitalRepository;

    private final LabTestRepository labTestRepository;

    private final IPackageService packageService;



    @Override
    public List<ServiceMasterResponse> getServiceByServiceType(String hospitalId, PatientServiceType serviceType) {
        log.info("Getting service by type " +serviceType);

        if(!Arrays.stream(PatientServiceType.values()).anyMatch(s -> s.toString().equals(serviceType.name()))) {
            throw new ResourceNotFoundExeception("Invalid Service Type.");
        }

        if(PatientServiceType.PACKAGE == serviceType) {
            return  packageService.getPackageAsService(hospitalId);
        }

        if(serviceType == PatientServiceType.LAB_TEST) {
            return  labTestRepository.findAllByHospitalIdAndStatus(hospitalId);
        }
        return serviceRepository.findByServiceTypeAndStatusTrue(hospitalId, serviceType);
    }

    @Override
    public String createService(CreateServiceRequest createServiceRequest) {
       log.info("Check if duplicate name");
        validateOtherEntities(createServiceRequest);

        boolean isEdit = Boolean.valueOf(Boolean.FALSE);
        if(!ObjectUtils.isEmpty(createServiceRequest.getId())) {
            isEdit = true;
        }
        if(!isEdit && serviceRepository.existsByServiceNameIgnoreCaseAndHospitalIdAndStatusTrue(createServiceRequest.getServiceName(),createServiceRequest.getHospitalId())){
           throw new EntityAlreadyExistsException("Service name already exists for this hospital");
       }

        if(isEdit && !serviceRepository.existsById(createServiceRequest.getId())) {
            throw new ResourceNotFoundExeception("Invalid service");
        }

        String uuid= isEdit ? createServiceRequest.getId() : String.valueOf(UUID.randomUUID());

        Service service = Service.builder().
                id(uuid).
                dailyService(createServiceRequest.isDailyService()).
                defaultService(createServiceRequest.isDefaultService()).
                restrictedService(createServiceRequest.isRestrictedService()).
                chargesEditable(createServiceRequest.isChargesEditable()).
                status(true).
                departmentId(createServiceRequest.getDepartmentId()).
                echsNumber(createServiceRequest.getEchsNumber()).
                serviceName(createServiceRequest.getServiceName()).
                serviceType(createServiceRequest.getServiceType()).
                ipdCharges(createServiceRequest.getIpdCharges()).
                opdCharges(createServiceRequest.getOpdCharges()).
                discountAvailable(createServiceRequest.isDailyService()).
                status(true).
                hospital(new Branch(createServiceRequest.getHospitalId())).
                organisation(new Organisation(createServiceRequest.getOrganisationId())).
                build();

        if(!isEdit) {
            service.setServiceCodeNumber(this.getServiceCodePrefix(createServiceRequest.getServiceType()) + "-" + this.getCodeForService());
        }

        serviceRepository.save(service);
        return uuid;
    }

    @Override
    @Transactional
    public void deleteService(String serviceId) {
        if(!serviceRepository.existsById(serviceId)){
            throw new ResourceNotFoundExeception("Service doesn't exists");
        }
        serviceRepository.deleteService(serviceId);
    }

    @Override
    public List<ServiceMasterResponse> getAllServices(BaseRequest baseRequest) {
        List<Service> pageableServiceList= serviceRepository.findByHospitalIdAndStatusTrue(baseRequest.getHospitalId());
        return convertToResponse(pageableServiceList);
    }

    private List<ServiceMasterResponse> convertToResponse(List<Service> pagableServiceList) {
        return pagableServiceList.stream().map(new Converter<Service, ServiceMasterResponse>() {
            @Override
            protected ServiceMasterResponse doForward(Service service) {
                return new ServiceMasterResponse(service);
            }
            @Override
            protected Service doBackward(ServiceMasterResponse serviceMasterResponse) {
                return null;
            }
        }).collect(Collectors.toList());
    }

    @Override
    public List<ServiceMasterResponse> getAllDefaultServices(BaseRequest baseRequest) {
        List<Service> pageableServiceList= serviceRepository.findByHospitalIdAndDefaultServiceTrueAndStatusTrue(baseRequest.getHospitalId());
        return convertToResponse(pageableServiceList);

    }

    @Override
    public Service getServiceById(String serviceId) {
        if(!serviceRepository.existsByIdAndStatus(serviceId, Boolean.valueOf(true))) {
            throw new ResourceNotFoundExeception("Service id is invalid");
        }

        return serviceRepository.findById(serviceId).get();
    }

    private void validateOtherEntities(CreateServiceRequest createServiceRequest) {
        if(!organisationRepository.existsById(createServiceRequest.getOrganisationId())){
            throw new ResourceNotFoundExeception("Organisation not found");
        }

        if(!hospitalRepository.existsById(createServiceRequest.getHospitalId())){
            throw new ResourceNotFoundExeception("Hospital not found");
        }
    }

    private String getCodeForService() {
        String uuid = String.valueOf(UUID.randomUUID()).subSequence(0, 5).toString();
        return uuid.toUpperCase();
    }

    private String getServiceCodePrefix(PatientServiceType serviceType) {
        String prefix = "";
        switch (serviceType) {
            case OPD:
                prefix = "o";
                break;
            case IPD:
                prefix = "i";
                break;
            case SERVICE:
                prefix = "s";
                break;
            case RADIOLOGY:
                prefix = "r";
                break;
            case PATHOLOGY:
                prefix = "p";
                break;
            default:
                prefix = "ser";
                break;
        }

        return prefix.toUpperCase();

    }
}
