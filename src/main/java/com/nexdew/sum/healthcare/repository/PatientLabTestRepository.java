package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.entity.PatientLabTest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PatientLabTestRepository extends JpaRepository<PatientLabTest, String> {


    Optional<PatientLabTest> findByLabTestId(String id);
}