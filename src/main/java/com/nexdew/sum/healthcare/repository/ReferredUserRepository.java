package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.entity.ReferredUser;
import com.nexdew.sum.healthcare.model.dto.StaffDTO;
import com.nexdew.sum.healthcare.model.response.ReferredUserResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReferredUserRepository extends PagingAndSortingRepository<ReferredUser, String> {
    @Query(value = "Select new com.nexdew.sum.healthcare.model.response.ReferredUserResponseDTO(r) from ReferredUser r where r.hospital.id=:hospitalId " +
            "and (COALESCE(:type) is null or r.type.id=:type) " +
            "and (COALESCE(:mobileNumber) is null or r.mobileNumber=:mobileNumber) " +
            "and (COALESCE(:name) is null or locate(:name, lower(r.name)) > 0) " +
            "and r.status=true"
    )
    Page<ReferredUserResponseDTO> getUsers(
            @Param("hospitalId") String hospitalId,
            @Param("type") String type,
            @Param("mobileNumber") String mobileNumber,
            @Param("name") String name,
            PageRequest pagination
    );

    boolean existsByIdAndStatus(String id, boolean status);

    @Modifying
    @Query(value = "Update ReferredUser r set r.status = false where r.id=:userId")
    void deleteUser(String userId);

    @Query(value = "Select new com.nexdew.sum.healthcare.model.response.ReferredUserResponseDTO(r) from ReferredUser r where r.hospital.id=:hospitalId and r.id=:userId and r.status=true")
    ReferredUserResponseDTO getUser(String hospitalId, String userId);

    @Query(value = "Select new com.nexdew.sum.healthcare.model.dto.StaffDTO(r) from ReferredUser r where r.hospital.id=:hospitalId and r.status=true")
    List<StaffDTO> getReferredUserAsDropDown(String hospitalId);
}
