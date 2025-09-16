package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.entity.IpdAdditionalDoctors;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface IpdAdditonalDoctorRepository  extends JpaRepository<IpdAdditionalDoctors,String> {

    List<IpdAdditionalDoctors> findAllByIpdDetailId(String ipdId);

    @Modifying
    @Query("update IpdAdditionalDoctors b set b.status=false where b.id=:id")
    void updateAdditionalDoctorStatus(@Param(value = "id") String id);
}
