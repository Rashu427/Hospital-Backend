package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.constants.PatientServiceType;
import com.nexdew.sum.healthcare.entity.Service;
import com.nexdew.sum.healthcare.model.response.ServiceMasterResponse;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ServiceRepository extends PagingAndSortingRepository<Service, String> {
    @Query("select new com.nexdew.sum.healthcare.model.response.ServiceMasterResponse(sm) from Service sm where sm.serviceType=:serviceType and sm.hospital.id=:hospitalId and status = true")
    List<ServiceMasterResponse> findByServiceTypeAndStatusTrue(@Param("hospitalId") String hospitalId, @Param("serviceType") PatientServiceType serviceType);
    boolean existsByServiceNameIgnoreCaseAndHospitalIdAndStatusTrue(String serviceName, String hospitalId);
    @Query("update Service sm set sm.status=false where sm.id = :serviceId ")
    @Modifying
    void deleteService(@Param("serviceId") String serviceId);
    List<Service> findByHospitalIdAndStatusTrue(String hospitalId);
    List<Service> findByHospitalIdAndDefaultServiceTrueAndStatusTrue(String hospitalId);
    Optional<Service>  findByIdAndDefaultServiceTrueAndStatusTrue(String serviceId);
    boolean existsByIdAndStatus(String serviceId, Boolean valueOf);
    Optional<Service> findByIdAndServiceType(String id,PatientServiceType serviceType);
}
