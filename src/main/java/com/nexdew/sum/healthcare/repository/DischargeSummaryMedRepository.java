package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.entity.DischargeSummaryMedicine;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface DischargeSummaryMedRepository extends  BaseRepository<DischargeSummaryMedicine,String> {


    @Modifying
    @Query("Delete From DischargeSummaryMedicine d  where d.dischargeSummary.id=:disId")
    void deleteByDisId(@Param(value = "disId") UUID disId);



}
