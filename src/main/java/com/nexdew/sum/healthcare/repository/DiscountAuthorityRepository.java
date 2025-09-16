package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.entity.DiscountAuthority;
import com.nexdew.sum.healthcare.model.response.DiscountAuthorityDto;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DiscountAuthorityRepository extends PagingAndSortingRepository<DiscountAuthority,String> {

    @Query("select new com.nexdew.sum.healthcare.model.response.DiscountAuthorityDto( da ) from DiscountAuthority da where da.hospital.id=:hospitalId and da.status=true")
    List<DiscountAuthorityDto> findByHospitalId(@Param("hospitalId") String hospitalId);

    @Modifying
    @Query("update DiscountAuthority d set d.status=false where d.id=:discountAuthorityId")
    void updateDiscountAuthorityStatus(@Param(value = "discountAuthorityId") String discountAuthorityId);

    boolean existsByAuthorityId(String authorityId);
    boolean existsByAuthorityIdAndStatus(String authorityId, Boolean status);
     DiscountAuthority getByAuthorityId(String authorityId);


}

