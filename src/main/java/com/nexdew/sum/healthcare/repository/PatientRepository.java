package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.entity.Patient;
import com.nexdew.sum.healthcare.model.response.PatientResponse;
import com.nexdew.sum.healthcare.model.response.PatientDropdownResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface PatientRepository extends BaseRepository<Patient, String> {

    Optional<Patient> findByPersonalDetailsId(String id);

    @Query(value = "select new com.nexdew.sum.healthcare.model.response.PatientResponse(p) from Patient p where p.branch.id = :hospitalId and p.uhid = :uhid and p.status = true")
    PatientResponse getPatientByUhid(@Param("hospitalId") String hospitalId, @Param("uhid") String uhid);

    Optional<Patient> findUserIdById(String id);



    @Query("select p from Patient p where   p.branch.id = :hospitalId  and p.status = :status and p.personalDetails.firstName = :firstName  and p.personalDetails.user.mobileNumber = :mobileNumber")
    Optional<Patient> getExistingPatient(
            @Param("hospitalId") String hospitalId,
            @Param("status") Boolean status,
            @Param("firstName") String firstName,
            @Param("mobileNumber") String mobileNumber);

    @Query(value = "select new com.nexdew.sum.healthcare.model.response.PatientResponse(p) from Patient p where p.personalDetails.user.id=:userId and p.personalDetails.user.status=true")
    List<PatientResponse> getPatientByUserId(@Param("userId") String userId);

    @Query(value = "select new com.nexdew.sum.healthcare.model.response.PatientDropdownResponse(p) from Patient p where p.branch.id = :hospitalId")
    List<PatientDropdownResponse> findByBranchId(@Param("hospitalId") String hospitalId);

    @Query(value = "Select new com.nexdew.sum.healthcare.model.response.PatientResponse(p) from Patient p where p.branch.id=:hospitalId " +
            "and (COALESCE(:mobileNumber) is null or p.personalDetails.user.mobileNumber=:mobileNumber) " +
            "and (COALESCE(:uhid) is null or p.uhid=:uhid) " +
            "and (COALESCE(:patientName) is null or lower(p.personalDetails.firstName) like %:patientName%) " +
            "and (COALESCE(:startDate) is null or COALESCE(:endDate) is null or p.createdDate BETWEEN cast(cast(:startDate as text) as timestamp) AND cast(cast(:endDate as text) as timestamp))" +
            "and p.status=true"
    )
    Page<PatientResponse> getPatients(
            @Param("hospitalId") String hospitalId,
            @Param("mobileNumber") String mobileNumber,
            @Param("patientName") String patientName,
            @Param("uhid") String uhid,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate,
            Pageable pageable
    );

    @Query(value = "Select new com.nexdew.sum.healthcare.model.response.PatientResponse(p) from Patient p where p.branch.id=:hospitalId  and p.status=true " +
            "order By  p.createdDate Desc ")
    Page<PatientResponse> getPatientUhid(
            @Param("hospitalId") String hospitalId,
            Pageable pageable
    );

    @Query(value = "select count(*) from Patient p where  (COALESCE(:hospital) is null or p.branch.id = :hospital)  and p.status=true and p.createdDate between :startDate and :endDate ")
    Integer getPatientCountBetweenDates(@Param(value = "hospital") String hospital, @Param(value = "startDate") Date startDate, @Param(value = "endDate") Date endDate);

    boolean existsByUhidAndBranchId(String uhid, String branchId);

    Optional<Patient> findByUhid(String uhid);

    @Query(value = "SELECT * FROM organisation.patient where branch_branch_id= :hospitalId and status=true order by created_date desc limit 1", nativeQuery = true)
    Patient findTopRecord(@Param(value = "hospitalId") String hospitalId);

    @Query(value = "SELECT 1 FROM Patient p where p.branch.id = :hospitalId and p.status=true order by p.createdDate Desc ")
    Patient findTopRecordNew(@Param(value = "hospitalId") String hospitalId);

    @Query(value = "select count(*) from Patient p where  (COALESCE(:hospitalId) is null or p.branch.id = :hospitalId)  and p.status=true ")
    Integer getPatientCountByHospitalId(@Param(value = "hospitalId") String hospitalId);

    List<Patient> findAllByPersonalDetailsUserMobileNumber(String mobileNumber);

}
