package com.nexdew.sum.healthcare.model.response;


import com.nexdew.sum.healthcare.entity.PackageService;
import lombok.NoArgsConstructor;

@NoArgsConstructor
public class PackageServiceResponse {
    private String id;
    private String packageId;
    private ServiceMasterResponse service;
    private LabResponse lab;
    private double amount;

    public PackageServiceResponse(PackageService packageService) {
        this.id = packageService.getId();
        this.packageId = packageService.getPackages().getId();
        this.service = packageService.getService() != null ? new ServiceMasterResponse(packageService.getService()) : null;
        this.lab = packageService.getLab() != null ? new LabResponse(packageService.getLab()) : null;
        this.amount = packageService.getAmount();
    }
}
