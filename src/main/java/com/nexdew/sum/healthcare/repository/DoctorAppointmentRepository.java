package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.constants.SlotBookingEnum;
import com.nexdew.sum.healthcare.entity.DoctorAppointment;
import com.nexdew.sum.healthcare.model.dto.DoctorAppointmentDto;
import com.nexdew.sum.healthcare.model.request.GetAppointmentRequest;
import com.nexdew.sum.healthcare.model.response.AppointmentResponse;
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

@Repository
public interface DoctorAppointmentRepository extends PagingAndSortingRepository<DoctorAppointment,String> {
    boolean existsByAppointmentDateAndAppointmentNumberAndHospitalIdAndStatusTrue(Date appointmentDate, String appointmentNumber, String hospitalId);

    boolean existsByAppointmentDateAndMobileNumberAndDoctorIdAndStatusTrue(Date appointmentDate, String mobileNumber, String doctorId);

    boolean existsByAppointmentStartTimeAndAppointmentEndTimeAndDoctorIdAndStatusTrue(Date appointmentStartTime, Date appointmentEndTime, String doctorId);

    boolean existsByIdAndMobileNumber(String appointmentId, String mobileNumber);

    @Query(value = "Select new com.nexdew.sum.healthcare.model.response.AppointmentResponse(d) from DoctorAppointment d where d.hospital.id=:#{#getAppointmentRequest.hospitalId} " +
            "and (COALESCE(:#{#getAppointmentRequest.doctorId}) is null or d.doctor.id=:#{#getAppointmentRequest.doctorId}) " +
            "and (COALESCE(:#{#getAppointmentRequest.appointmentStartDate}) is null or COALESCE(:#{#getAppointmentRequest.appointmentEndDate}) is null or d.appointmentDate BETWEEN cast(cast(:#{#getAppointmentRequest.appointmentStartDate} as text) as timestamp) AND cast(cast(:#{#getAppointmentRequest.appointmentEndDate} as text) as timestamp)) " +
            "and (COALESCE(:#{#getAppointmentRequest.appointmentNumber}) is null or d.appointmentNumber=:#{#getAppointmentRequest.appointmentNumber}) " +
            "and (COALESCE(:#{#getAppointmentRequest.mobileNumber}) is null or d.mobileNumber=:#{#getAppointmentRequest.mobileNumber}) " +
            "and (COALESCE(:#{#getAppointmentRequest.patientName}) is null or d.patientName like %:#{#getAppointmentRequest.patientName}%) " +
            "and d.status = true"
    )
    Page<AppointmentResponse> findAppointments(@Param("getAppointmentRequest") GetAppointmentRequest getAppointmentRequest,Pageable pageable);

    @Query(value = "Select new com.nexdew.sum.healthcare.model.response.AppointmentResponse(d) from DoctorAppointment d where d.doctor.id=:doctorId and d.appointmentDate=:appointmentDate and d.status = true")
    List<AppointmentResponse> findAppointmentByDoctorIdAndDate(@Param("doctorId") String doctorId,
                                                               @Param("appointmentDate") Date appointmentDate);

    @Query(value = "Select new com.nexdew.sum.healthcare.model.dto.DoctorAppointmentDto(d) from DoctorAppointment d where d.id = :appointmentId and status = true")
    DoctorAppointmentDto findByAppointmentId(@Param(value = "appointmentId") String appointmentId);

    @Modifying
    @Query(value = "Update DoctorAppointment da set da.status=false where da.id=:id")
    void cancelAppointment(@Param(value = "id") String appointmentId);

    @Query(value = "select count(*) from DoctorAppointment da where da.hospital.id = :hospital and da.appointmentDate = :date")
    Integer getAppointmentNumber(@Param(value = "hospital") String hospital, @Param(value = "date") Date date);

    @Query(value = "select count(*) from DoctorAppointment da where  (COALESCE(:hospital) is null or da.hospital.id = :hospital)  and da.status=true and da.appointmentDate between :startDate and :endDate ")
    Integer getAppointmentCountBetweenDates(@Param(value = "hospital") String hospital, @Param(value = "startDate") Date startDate,@Param(value = "endDate") Date endDate);

    @Modifying
    @Transactional
    @Query(value = "update DoctorAppointment da set da.appointmentStatus = :status where id = :id")
    int updateAppointmentStatus(@Param("id") String id,@Param("status") SlotBookingEnum status);
}
