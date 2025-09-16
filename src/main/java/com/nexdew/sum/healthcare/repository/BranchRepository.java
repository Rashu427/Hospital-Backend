package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.entity.Branch;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.validation.constraints.NotNull;

@Repository
public interface BranchRepository extends BaseRepository<Branch, String> {


	boolean existsByEmailIgnoreCaseAndStatus(String hospitalEmail, boolean b);

	boolean existsByNameIgnoreCaseAndStatus(@NotNull String hospitalName,boolean status);

	Page<Branch> findAllByOrganisationIdAndStatus(String orgId,Boolean status, Pageable  pageable);

	@Modifying
	@Query("update Branch b set b.status=false where b.id=:hospitalId")
	void updateHospitalStatus(@Param(value = "hospitalId") String hospitalId);

}
