package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.entity.PatientDischarge;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PatientDischargeRepository extends BaseRepository<PatientDischarge, String> {
    Optional<PatientDischarge> findByIpdDetailsIdAndStatus(String ipdId, boolean status);

    @Modifying
    @Query(value = "Update PatientDischarge i set i.status = false where  i.id = :id")
    void updateDischargeStatus(String id);
}
