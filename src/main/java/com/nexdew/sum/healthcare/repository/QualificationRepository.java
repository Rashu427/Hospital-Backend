package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.nexdew.sum.healthcare.entity.Qualification;

import java.util.List;

@Repository
public interface QualificationRepository extends JpaRepository<Qualification, String> {
    List<Qualification> findByUserId(String id);

}
