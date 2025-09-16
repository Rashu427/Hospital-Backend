package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.constants.WeekDay;
import com.nexdew.sum.healthcare.entity.DoctorSlot;
import com.nexdew.sum.healthcare.model.response.DoctorSlotResponse;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorSlotRepository extends PagingAndSortingRepository<DoctorSlot,String> {
    boolean existsByDoctorIdAndWeekDay(String doctorId, WeekDay weekDay);

    @Query(value = "select new com.nexdew.sum.healthcare.model.response.DoctorSlotResponse(ds) from DoctorSlot ds where ds.doctor.id=:doctorId and status=true")
    List<DoctorSlotResponse> getSlotsByDoctorId(@Param(value = "doctorId") String doctorId);

    List<DoctorSlot> findAllByDoctorIdAndStatus(String doctorId, Boolean status);

    Optional<DoctorSlot> findAllByDoctorIdAndStatusAndWeekDay(String doctorId, Boolean status, WeekDay day);


    boolean existsByIdAndDoctorId(String slotId, String doctorId);

   @Query(value = "update DoctorSlot ds set ds.status=false where ds.id=:slotId")
   @Modifying
   void deleteSlot(@Param(value = "slotId") String slotId);
}
