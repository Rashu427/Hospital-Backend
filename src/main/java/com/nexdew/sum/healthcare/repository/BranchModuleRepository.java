package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.entity.BranchModule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BranchModuleRepository extends JpaRepository<BranchModule, String> {

    List<BranchModule> findAllByBranchId(String branchId);
}
