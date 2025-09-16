package com.nexdew.sum.healthcare.service;

import com.nexdew.sum.healthcare.model.request.BaseRequest;
import com.nexdew.sum.healthcare.model.request.CreatePackageRequest;
import com.nexdew.sum.healthcare.model.response.PackageResponse;

import com.nexdew.sum.healthcare.model.response.ServiceMasterResponse;
import org.springframework.data.domain.Page;

import java.util.List;

public interface IPackageService {
    void savePackage(CreatePackageRequest createPackageRequest);

    Page<PackageResponse> getPackages(BaseRequest baseRequest);

    PackageResponse getPackageByPackageId(String packageId);

    List<ServiceMasterResponse> getPackageAsService(String hospitalId);
}
