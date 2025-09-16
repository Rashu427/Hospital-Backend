package com.nexdew.sum.healthcare.service.impl;

import com.nexdew.sum.healthcare.constants.Message;
import com.nexdew.sum.healthcare.constants.ServicesTypes;
import com.nexdew.sum.healthcare.entity.*;
import com.nexdew.sum.healthcare.entity.Package;
import com.nexdew.sum.healthcare.exception.ResourceNotFoundExeception;
import com.nexdew.sum.healthcare.model.request.BaseRequest;
import com.nexdew.sum.healthcare.model.request.CreatePackageRequest;
import com.nexdew.sum.healthcare.model.response.PackageResponse;

import com.nexdew.sum.healthcare.model.response.ServiceMasterResponse;
import com.nexdew.sum.healthcare.repository.BranchRepository;
import com.nexdew.sum.healthcare.repository.PackageRepository;
import com.nexdew.sum.healthcare.repository.PackageServiceRepository;
import com.nexdew.sum.healthcare.service.IPackageService;
import com.nexdew.sum.healthcare.util.HealthCareUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@org.springframework.stereotype.Service
@RequiredArgsConstructor
public class PackageServiceImpl implements IPackageService {

    private final BranchRepository hospitalRepository;
    private final PackageRepository packageRepository;
    private final PackageServiceRepository packageServiceRepository;
    @Override
    public void savePackage(CreatePackageRequest createPackageRequest) {
        if(!hospitalRepository.existsByIdAndStatus(createPackageRequest.getHospitalId(), true)) {
            throw new ResourceNotFoundExeception(Message.NO_HOSPITAL_EXIST);
        }


        if(createPackageRequest.getServices().isEmpty()) {
            throw new ResourceNotFoundExeception("Please add a valid list of service");
        }

        String uniqueId = HealthCareUtils
                .createUniqueId(createPackageRequest.getHospitalId() + new Date() + UUID.randomUUID());

        Package pack = Package.builder()
                .id(uniqueId)
                .name(createPackageRequest.getName())
                .amount(createPackageRequest.getAmount())
                .chargesEditable(createPackageRequest.isChargesEditable() )
                .discountAvailable(createPackageRequest.isDiscountAvailable())
                .hospital(Branch.builder().id(createPackageRequest.getHospitalId()).build())
                .status(true)
                .build();

        packageRepository.save(pack);

        List<PackageService> pService =  createPackageRequest.getServices().stream().map(service -> {
            String pServiceId = HealthCareUtils
                    .createUniqueId(service.getServiceId() + new Date() + UUID.randomUUID());

            return PackageService.builder()
                    .id(pServiceId)
                    .packages(pack)
                    .service(!ServicesTypes.LAB_TEST.equals(service.getServiceType()) ? Service.builder().id(service.getServiceId()).build() : null)
                    .lab(ServicesTypes.LAB_TEST.equals(service.getServiceType()) ? LabTest.builder().id(service.getServiceId()).build() : null)
                    .amount(service.getAmount())
                    .status(true)
                    .hospital(Branch.builder().id(createPackageRequest.getHospitalId()).build())
                    .build();
        }).collect(Collectors.toList());

        packageServiceRepository.saveAll(pService);
    }

    @Override
    public Page<PackageResponse> getPackages(BaseRequest baseRequest) {
        PageRequest pagination = PageRequest.of(baseRequest.getPageNumber(), baseRequest.getPageSize());
        if(baseRequest.getSortField() != null) {
            pagination = pagination.withSort(Sort.by(new Sort.Order(Sort.Direction.valueOf(baseRequest.getSortDirection().toUpperCase()), baseRequest.getSortField())));
        } else {
            pagination = pagination.withSort(Sort.by(new Sort.Order(Sort.Direction.DESC, "createdDate")));
        }

        return packageRepository.getPackages(baseRequest.getHospitalId(), pagination);
    }

    @Override
    public PackageResponse getPackageByPackageId(String packageId) {
        Optional<Package> pack = packageRepository.findById(packageId);
        if(pack.isEmpty())
        {
            throw new ResourceNotFoundExeception(Message.INVALID_PACKAGE);
        }
        PackageResponse packageResponse = new PackageResponse(pack.get());
        packageResponse.setPackageServices(packageServiceRepository.getPackageServicesByPackageId(packageId));
        return packageResponse;
    }

    @Override
    public List<ServiceMasterResponse> getPackageAsService(String hospitalId) {
        return packageRepository.getPackagesList(hospitalId);
    }
}
