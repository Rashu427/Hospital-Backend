package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.entity.IpdDoctorVisit;

import com.nexdew.sum.healthcare.model.response.IpdDoctorVisitResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.repository.PagingAndSortingRepository;

import java.util.List;

@Repository
public interface IpdDoctorVisitRepository extends PagingAndSortingRepository<IpdDoctorVisit, String> {

    @Modifying
    @Query("update ipdDoctorVisit d set d.status=false where d.id=:id")
    void  updateDoctorVisitStatus(@Param(value = "id") String id);



    List<IpdDoctorVisitResponse> findByIpdDetailId(String ipdId);
    @Query(value = "Select new com.nexdew.sum.healthcare.model.response.IpdDoctorVisitResponse(d) from ipdDoctorVisit d where d.ipdDetail.id=:ipdId and d.hospital.id=:hospitalId")
    Page<IpdDoctorVisitResponse> findAll(@Param("ipdId") String ipdId,@Param("hospitalId") String hospitalId,
                             PageRequest pagination);




}
