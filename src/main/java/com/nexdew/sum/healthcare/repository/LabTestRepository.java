package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.entity.LabTest;
import com.nexdew.sum.healthcare.model.request.LabRequest;
import com.nexdew.sum.healthcare.model.response.LabResponse;
import com.nexdew.sum.healthcare.model.response.ServiceMasterResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LabTestRepository extends BaseRepository<LabTest,String> {

    boolean existsByCodeIgnoreCaseAndHospitalIdAndStatusTrue(String code, String hospitalId);

    @Query(value = "select new com.nexdew.sum.healthcare.model.response.LabResponse(lt) from LabTest lt where lt.hospital.id=:hospitalId and lt.status=true " +
                    "and (COALESCE(:labName) is null or lower(lt.testName) like %:labName%) " +
                    "and (COALESCE(:labCode) is null or lower(lt.code)=:labCode) "
    )
    Page<LabResponse> findByHospitalIdAndStatus(@Param(value = "hospitalId") String hospitalId,
                                                @Param(value = "labName") String labName,
                                                @Param(value = "labCode") String labCode,
                                                Pageable pageable);

    @Query(value="select new com.nexdew.sum.healthcare.model.request.LabRequest(lt) from LabTest lt where lt.id=:labId and lt.status=true")
    LabRequest findLabById(@Param("labId") String labId);

    @Query(value = "select new com.nexdew.sum.healthcare.model.response.ServiceMasterResponse(l) from LabTest l where l.hospital.id=:hospitalId and l.status=true")
    List<ServiceMasterResponse> findAllByHospitalIdAndStatus(@Param(value = "hospitalId") String hospitalId);

    @Modifying
    @Query("update LabTest lt set lt.status=false where lt.id=:labId")
    void deleteLab(String labId);
}
