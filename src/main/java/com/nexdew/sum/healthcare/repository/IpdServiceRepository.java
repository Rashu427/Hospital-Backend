package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.constants.IpdServiceType;
import com.nexdew.sum.healthcare.entity.IpdServiceRecord;
import com.nexdew.sum.healthcare.model.dto.IpdServiceRecordDto;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;
import java.util.Optional;


public interface IpdServiceRepository extends JpaRepository<IpdServiceRecord, String> {


    @Query("select new com.nexdew.sum.healthcare.model.dto.IpdServiceRecordDto(t) from IpdServiceRecord t where t.ipdDetail.id=:ipdId order by createdDate desc")
    List<IpdServiceRecordDto> getAllServicesByIpd(@Param("ipdId") String ipdId);

    List<IpdServiceRecord> findByIpdDetailId(String id);
    List<IpdServiceRecord> findAllByIpdDetailIdAndDefaultServiceTrue(String ipdId);

    @Modifying
    @Query("update IpdServiceRecord b set b.status=false where b.id=:id")
    void updateIpdServiceStatus(@Param(value = "id") String id);

    @Modifying
    @Query(value = "Update IpdServiceRecord i set i.endDate = :endDate where  i.id=:id")
    void updateEndDate(@Param("id") String id, @Param("endDate") Date endDate);

   Optional<IpdServiceRecord> findByIpdDetailIdAndEndDateNull(String ipd);
    Optional<IpdServiceRecord> findByIpdDetailIdAndIpdServiceTypeAndEndDateNull(String ipd, IpdServiceType ipdServiceType);
    Optional<IpdServiceRecord> findByIpdDetailIdAndIpdServiceType(String ipd,IpdServiceType ipdServiceType);


}
