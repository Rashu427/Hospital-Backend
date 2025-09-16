package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.model.response.AddressResponseDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.nexdew.sum.healthcare.entity.Address;

import java.util.List;

@Repository
public interface AddressRepository extends JpaRepository<Address,String>{

    //user can have multiple address
    Address findByUserProfileIdAndForemost(String id, Boolean foremost);

    List<Address> findByUserProfileId(String id);

    @Query(value = "Select new com.nexdew.sum.healthcare.model.response.AddressResponseDTO(a) from Address a where a.userProfile.id=:id")
    AddressResponseDTO findByUserProfile(String id);



}
