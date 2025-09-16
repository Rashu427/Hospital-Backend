package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.entity.TPA;
import com.nexdew.sum.healthcare.model.response.TPADropDownDTO;
import com.nexdew.sum.healthcare.model.response.TPAResponse;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.repository.PagingAndSortingRepository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

@Repository
public interface TPARepository extends PagingAndSortingRepository<TPA, String> {

    @Modifying
    @Query("update TPA d set d.status=false where d.id=:tpaId")
    void updateTPAStatus(@Param(value = "tpaId") String tpaId);


    Optional<TPA> findById(String tpaId);

    Optional<TPA> findByNameAndStatusTrue(String name);


    @Query(value = "Select new com.nexdew.sum.healthcare.model.response.TPAResponse(d) from TPA d where d.hospital.id=:hospitalId " +
            "and (COALESCE(:name) is null or lower(d.name) like %:name%)" +
            "and d.status=true")
    Page<TPAResponse> findTpa(@Param("hospitalId") String hospitalId,
                              @Param("name") String name,
                              PageRequest pagination);
    @Query(value = "Select new com.nexdew.sum.healthcare.model.response.TPADropDownDTO(d) from TPA d where d.hospital.id=:hospitalId " +
                 "and d.status=true")
    List<TPADropDownDTO> getAllTpaList(@Param("hospitalId") String hospitalId);


}
