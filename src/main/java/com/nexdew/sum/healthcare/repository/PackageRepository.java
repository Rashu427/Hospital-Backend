package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.entity.Package;
import com.nexdew.sum.healthcare.model.response.PackageResponse;
import com.nexdew.sum.healthcare.model.response.ServiceMasterResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PackageRepository extends PagingAndSortingRepository<Package, String> {
    @Query(value = "Select new com.nexdew.sum.healthcare.model.response.PackageResponse(p) from Package p where p.hospital.id=:hospitalId and p.status=true")
    Page<PackageResponse> getPackages(@Param("hospitalId") String hospitalId, PageRequest pagination);

    @Query(value = "Select new com.nexdew.sum.healthcare.model.response.ServiceMasterResponse(p) from Package p where p.hospital.id=:hospitalId and p.status=true")
    List<ServiceMasterResponse> getPackagesList(@Param("hospitalId") String hospitalId);
}
