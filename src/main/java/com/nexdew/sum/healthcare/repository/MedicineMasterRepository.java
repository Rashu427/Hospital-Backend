package com.nexdew.sum.healthcare.repository;


import com.nexdew.sum.healthcare.entity.MedicineMaster;
import com.nexdew.sum.healthcare.model.response.DoctorResponse;
import com.nexdew.sum.healthcare.model.response.MedicineResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface MedicineMasterRepository extends BaseRepository<MedicineMaster, UUID>{

    boolean existsByMedicineNameIgnoreCase(String medName);

   List<MedicineMaster> findByHospitalIdAndStatus(String hospitalId, Boolean status);

    @Modifying
    @Query("update MedicineMaster i set i.status =false  where i.id =:medicineId")
    public  void  updateMedStatus(@Param(value = "medicineId") UUID medicineId);

    @Query(value = "Select new com.nexdew.sum.healthcare.model.response.MedicineResponse(d) from MedicineMaster d  where d.hospital.id=:hospitalId and d.status=true ")
    Page<MedicineResponse> findMedicines(@Param("hospitalId") String hospitalId,
            PageRequest pagination
    );






}
