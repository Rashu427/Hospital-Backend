package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.constants.PatientServiceType;
import com.nexdew.sum.healthcare.constants.ServiceStatus;
import com.nexdew.sum.healthcare.entity.IpdDetail;
import com.nexdew.sum.healthcare.entity.PatientServiceRecord;
import com.nexdew.sum.healthcare.model.dto.PatientServiceRecordDTO;
import com.nexdew.sum.healthcare.model.response.OrderItemDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;
import java.util.Optional;

public interface PatientServiceRepository extends BaseRepository<PatientServiceRecord, String> {

    Optional<PatientServiceRecord> findByIpdDetailIdAndPatientServiceTypeAndEndDateNull(String ipdId, PatientServiceType patientServiceType);
    List<PatientServiceRecord> findByIpdDetailIdAndPatientServiceTypeOrderByEndDateDesc(String ipdId,PatientServiceType patientServiceType);

    @Query(value = "select s from  PatientServiceRecord s where s.status=true and s.opd.id = :opdId and s.patientServiceType in (:serviceType)")
    List<PatientServiceRecord> findOpds(@Param("opdId") String opdId, @Param("serviceType") List<PatientServiceType> patientServiceTypes);

    @Query(value = "select oi from PatientServiceRecord oi where oi.orderId = :orderId and oi.status=true order by oi.createdDate asc")
    List<PatientServiceRecord> findDetailByOrderId(String orderId);

    @Modifying
    @Query(value = "Update PatientServiceRecord i set i.endDate = :endDate where  i.id=:id")
    void updateEndDate(@Param("id") String id, @Param("endDate") Date exitDate);

    @Modifying
    @Query(value = "Update PatientServiceRecord i set i.status = false where  i.id = :id")
    void updatePatientService(@Param("id") String id);

    @Modifying
    @Query(value = "Update PatientServiceRecord i set i.serviceStatus = :serviceStatus where  i.ipdDetail.id = :ipdDetailId")
    void updatePatientServiceStatus(@Param("ipdDetailId") String ipdDetailId,@Param("serviceStatus") ServiceStatus serviceStatus);

    List<PatientServiceRecord> findByPatientIdAndServiceStatus(String patientId, ServiceStatus serviceStatus);

    List<PatientServiceRecord> findByIdInAndStatus(List<String> serviceIds, boolean status);

    Optional<PatientServiceRecord> findByPatientIdAndServiceStatusAndPatientServiceType(String patientId, ServiceStatus serviceStatus, PatientServiceType patientServiceType);
    List<PatientServiceRecord> findByIpdDetailAndStatus(IpdDetail ipd, boolean status);

    PatientServiceRecord findByIpdDetailAndEntityIdAndPatientServiceTypeAndStatus(IpdDetail ipd, String entityId, PatientServiceType patientServiceType, boolean status);

    PatientServiceRecord findByEntityId(String entityId);
}
