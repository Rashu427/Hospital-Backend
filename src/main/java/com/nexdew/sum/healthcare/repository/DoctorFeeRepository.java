package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.entity.DoctorFee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DoctorFeeRepository extends JpaRepository<DoctorFee, String> {
    List<DoctorFee> findAllByDoctorId(String doctorId);
}
