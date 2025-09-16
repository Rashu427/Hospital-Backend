package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.constants.IpdMode;
import com.nexdew.sum.healthcare.constants.IpdStatus;
import com.nexdew.sum.healthcare.entity.IpdDetail;
import com.nexdew.sum.healthcare.entity.Patient;
import com.nexdew.sum.healthcare.model.response.IpdDetailResponse;


import com.nexdew.sum.healthcare.model.response.IpdPageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface IpdDetailRepository extends BaseRepository<IpdDetail, String> {
    boolean existsByIpdNumberAndStatus(String ipdNumber, boolean status);
    Optional<IpdDetail> findByIpdNumber(String ipdNumber);
    @Modifying
    @Query("update IpdDetail i set i.ipdStatus = :ipdStatus  where i.id = :id")
    void updateIpdStatus(@Param(value = "ipdStatus") IpdStatus ipdStatus, @Param(value = "id") String id);

    @Modifying
    @Query("update IpdDetail i set i.bedDetails = :bedDetails  where i.id = :id")
    void updateWardDetails(@Param(value = "bedDetails") String wardDetails, @Param(value = "id") String id);
    @Query(value = "select count(*) from IpdDetail id where  (COALESCE(:hospital) is null or id.hospital.id = :hospital)  and id.status=true and id.ipdStatus=:ipdStatus and id.createdDate between :startDate and :endDate ")
    Integer getActiveIPDCountBetweenDates(@Param(value = "hospital") String hospital, @Param(value = "ipdStatus") IpdStatus ipdStatus, @Param(value = "startDate") Date startDate, @Param(value = "endDate") Date endDate);
    @Query(value = "Select new com.nexdew.sum.healthcare.model.response.IpdDetailResponse(o) from IpdDetail o  where o.hospital.id=:hospitalId " +
            "and (COALESCE(:uhid) is null or o.patient.uhid=:uhid) " +
            "and (COALESCE(:patientName) is null or lower(o.patient.personalDetails.firstName) like %:patientName%)  " +
            "and (COALESCE(:startDate) is null or COALESCE(:endDate) is null or o.createdDate BETWEEN cast(cast(:startDate as text) as timestamp) AND cast(cast(:endDate as text) as timestamp))" +
            "and o.status=true ")

    Page<IpdDetailResponse> findIpd(
            @Param("hospitalId") String hospitalId,
            @Param("uhid") String uhid,
            @Param("patientName") String patientName,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate,
            Pageable pageable
    );

    @Query(value = "select count(*) from IpdDetail da where  (COALESCE(:hospital) is null or da.hospital.id = :hospital) and da.createdDate between :startDate and :endDate ")
    Integer getIpdNumberBetweenDates(@Param(value = "hospital") String hospital, @Param(value = "startDate") Date startDate,@Param(value = "endDate") Date endDate);

    @Query(value = "select count(*) from IpdDetail p where  (COALESCE(:hospitalId) is null or p.hospital.id = :hospitalId)  and p.status=true ")
    Integer getIpdCountByHospitalId(@Param(value = "hospitalId") String hospitalId);

    @Query(value = "Select new com.nexdew.sum.healthcare.model.response.IpdPageResponse(p) from IpdDetail p where p.hospital.id=:hospitalId  and p.status=true " +
            "order By  p.createdDate Desc ")
    Page<IpdPageResponse> getIpdNumber(
            @Param("hospitalId") String hospitalId,
            Pageable pageable
    );

    boolean existsByPatientAndIpdStatusAndStatus(Patient patient, IpdStatus ipdStatus, boolean status);

}
