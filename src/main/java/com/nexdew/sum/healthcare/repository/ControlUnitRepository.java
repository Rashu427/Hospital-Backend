package com.nexdew.sum.healthcare.repository;


import com.nexdew.sum.healthcare.entity.Branch;
import com.nexdew.sum.healthcare.entity.ControlUnit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ControlUnitRepository extends BaseRepository<ControlUnit, String> {

	boolean existsByTypeAndBranchAndValueIgnoreCase(String type, Branch branch, String value);
    
    Page<ControlUnit> findAllByTypeIgnoreCaseAndStatus(String type,Boolean status,Pageable page);

    List<ControlUnit> findAllByStatusAndTypeAndBranchId(Boolean status, String type, String branch);

	List<ControlUnit> findByBranchAndStatus(Branch branch, Boolean status);

	@Modifying
	@Query("update ControlUnit c set c.status=false where c.id=:controlUnitId")
	void updateControlUnitStatus(@Param(value = "controlUnitId") String controlUnitId);

	ControlUnit findByTypeAndValueIgnoreCase(String getdepartmentType, String value);

}
