package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.entity.IpdBed;

import com.nexdew.sum.healthcare.model.response.IpdBedHistoryResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface IpdBedRepository extends BaseRepository<IpdBed, String> {

    Optional<IpdBed> findByIpdDetailIdAndExitDateNullAndStatusTrue(String ipd);
    Optional<IpdBed> findWardIdByIpdDetailIdAndExitDateNull(String ipd);
    List<IpdBed> findByIpdDetailIdOrderByBookDateDesc(String ipd);

    @Query(value = "select new com.nexdew.sum.healthcare.model.response.IpdBedHistoryResponse(d) from IpdBed d where  d.hospital.id = :hospitalId and d.ipdDetail.id = :ipdId order By d.bookDate DESC")
    List<IpdBedHistoryResponse> getBedHistoryByIpdId(@Param("hospitalId") String hospitalId, @Param("ipdId") String ipdId);

    List<IpdBed> getByIpdDetailIdAndHospitalId(String id, String hospitalId);

    @Modifying
    @Query(value = "Update IpdBed i set i.exitDate = :exitDate where  i.id=:id")
    void updateExitDate(@Param("id") String id, @Param("exitDate") Date exitDate);
}
