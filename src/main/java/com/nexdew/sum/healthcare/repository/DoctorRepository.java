package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.entity.Doctor;
import com.nexdew.sum.healthcare.model.response.DoctorDropDownDTO;
import com.nexdew.sum.healthcare.model.response.DoctorResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorRepository extends BaseRepository<Doctor, String> {


    Optional<Doctor> findByIdAndStatusTrue(String doctorId);

    @Query(value = "Select new com.nexdew.sum.healthcare.model.response.DoctorResponse(d) from Doctor d where d.hospital.id=:hospitalId " +
                    "and (COALESCE(:mobileNumber) is null or d.personalDetail.user.mobileNumber=:mobileNumber) " +
                    "and (COALESCE(:doctorName) is null or lower(d.personalDetail.firstName) like %:doctorName%) " +
                    "and d.status=true"
    )
    Page<DoctorResponse> findDoctor(
            @Param("hospitalId") String hospitalId,
            @Param("mobileNumber") String mobileNumber,
            @Param("doctorName") String doctorName,
            PageRequest pagination
    );

    @Query(value = "select new com.nexdew.sum.healthcare.model.response.DoctorDropDownDTO(d) from Doctor d where d.status = :status and d.hospital.id = :hospitalId and d.personalDetail.user.organisation.id = :organisationId")
    List<DoctorDropDownDTO> getAllDoctorForOrganisationAndHospital(@Param("organisationId") String organisationId, @Param("hospitalId") String hospitalId, @Param("status") Boolean status);

    @Modifying
    @Query("update Doctor d set d.status=false where d.id=:doctorId")
    void updateDoctorStatus(@Param(value = "doctorId") String doctorId);

    @Query(value = "select count(*) from Doctor d where  (COALESCE(:hospital) is null or d.hospital.id = :hospital)  and d.status=true and d.createdDate between :startDate and :endDate ")
    Integer getDoctorConvertedToOPD(@Param(value = "hospital") String hospital, @Param(value = "startDate") Date startDate,@Param(value = "endDate") Date endDate);

    Doctor findByStatusAndIsDefault(boolean status, boolean isDefault);

    @Query(value = "select new com.nexdew.sum.healthcare.model.response.DoctorDropDownDTO(d.id, d.personalDetail.firstName, d.personalDetail.avatar, d.department, d.designation, d.personalDetail.email) from Doctor d where d.hospital.id=:hospitalId and d.status=true and d.isDefault=true")
    DoctorDropDownDTO getDefaultDoctor(@Param(value = "hospitalId") String hospitalId);
}
