package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.constants.SlotBookingEnum;
import com.nexdew.sum.healthcare.entity.Opd;
import com.nexdew.sum.healthcare.model.dto.AmountCountDto;
import com.nexdew.sum.healthcare.model.response.OPDListResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.Date;
import java.util.List;
import java.util.Optional;


@Repository
public interface OpdRepository extends PagingAndSortingRepository<Opd, String> {
    Page<Opd> findAllByOrganisationIdAndHospitalIdAndStatus(String orgId, String hospId, boolean status, Pageable pageable);

    @Query(value = "Select new com.nexdew.sum.healthcare.model.response.OPDListResponse(o) from Opd o where o.hospital.id=:hospitalId  " +
                    "and (COALESCE(:mobileNumber) is null or o.patient.personalDetails.user.mobileNumber=:mobileNumber) " +
                    "and (COALESCE(:uhid) is null or o.patient.uhid=:uhid) " +
                    "and (COALESCE(:patientName) is null or lower(o.patient.personalDetails.firstName) like %:patientName%) " +
                    "and (COALESCE(:startDate) is null or COALESCE(:endDate) is null or o.createdDate BETWEEN cast(cast(:startDate as text) as timestamp) AND cast(cast(:endDate as text) as timestamp))" +
                    "and o.status=true"
    )
    Page<OPDListResponse> findOpd(
            @Param("hospitalId") String hospitalId,
            @Param("mobileNumber") String mobileNumber,
            @Param("patientName") String patientName,
            @Param("uhid") String uhid,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate,
            Pageable pageable
    );

    @Modifying
    @Query("update Opd r set r.status = false where r.id=:opdId")
    int deleteOpdById(@Param("opdId") String opdId);

    Page<Opd> findAllByOrganisationIdAndHospitalIdAndDoctorIdAndStatus(String organisationId, String hospitalId, String doctorId, boolean status, Pageable pageable);

    @Query("Select o from Opd o where o.patient.id = :patientId and o.createdDate > :opdDuration")
    List<Opd> getAllActiveOpdForPatient(String patientId, Date opdDuration);

    Boolean existsByAppointmentId(String id);

    Boolean existsByDoctorIdAndPatientIdAndStatus(String docId, String patId, Boolean status);


    Optional<Opd> findByDoctorIdAndPatientIdAndStatus(String docId,String patientId,Boolean status);



    @Query(value = "select opd.id from Opd opd where opd.expiredAt > :date1")
    List<String> getExpiryOPD(@Param("date1") Date yesterdayDate);

    @Modifying
    @Transactional
    @Query("update Opd opd set opd.opdStatus = :opdStatus where opd.id in :opdIds")
    int expireOpdById(@Param("opdIds") List<String> opdIds, @Param("opdStatus") SlotBookingEnum status);

    @Query("select new com.nexdew.sum.healthcare.model.dto.AmountCountDto(count(*),sum(o.receivedAmount)) from Opd  o where  (COALESCE(:hospitalId) is null or o.hospital.id=:hospitalId) and  o.createdDate between :startDate and :endDate  ")
    AmountCountDto getOpdCountAndAmount(@Param("hospitalId") String hospitalId,@Param("startDate") Date startDate,@Param("endDate") Date endDate);

    @Query("select count(*) from Opd o where  (COALESCE(:hospitalId) is null or o.hospital.id=:hospitalId) and  o.createdDate between :startDate and :endDate  and o.appointmentId is not null")
    Integer getAppointmentConvertedToOPD(@Param("hospitalId") String hospitalId,@Param("startDate") Date startDate,@Param("endDate") Date endDate);

    @Query(value = "select count(da) from Opd da where da.hospital.id=:hospitalId and da.doctor.id=:doctorId and da.createdDate BETWEEN cast(cast(:startDate as text) as timestamp)  AND cast(cast(:endDate as text) as timestamp)")
    Integer getDoctorSequence(@Param(value = "hospitalId") String hospitalId, @Param(value = "doctorId") String doctorId, @Param(value = "startDate") Date startDate,@Param(value = "endDate") Date endDate);


    @Query(value = "select p from Opd p where  p.hospital.id = :hospitalId  and p.doctor.id=:doctorId and p.patient.id=:patientId and p.status=true and p.createdDate between :startDate and :endDate")
    Optional <Opd> getExistingOpdDetail(@Param(value = "hospitalId") String hospitalId,@Param(value = "patientId") String patientId, @Param(value = "doctorId") String doctorId, @Param(value = "startDate") Date startDate,@Param(value = "endDate") Date endDate);




}
