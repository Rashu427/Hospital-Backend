package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.entity.HospitalForm;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface HospitalFormRepository extends BaseRepository<HospitalForm,String> {
    Optional<HospitalForm> findByHospitalId(String id);

}
