package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.entity.PackageService;
import com.nexdew.sum.healthcare.model.response.PackageServiceResponse;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PackageServiceRepository extends PagingAndSortingRepository<PackageService, String> {

    @Query(value = "select new com.nexdew.sum.healthcare.model.response.PackageServiceResponse(pS) from PackageService pS where pS.packages.id=:packageId and pS.status=true")
    List<PackageServiceResponse> getPackageServicesByPackageId(@Param("packageId") String packageId);

    List<PackageService> findByPackagesId(String packageId);


    List<PackageService> findByPackagesIdAndStatus(String packageId, Boolean aTrue);
}
