package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.entity.Organisation;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrganisationRepository extends BaseRepository<Organisation, String> {
	boolean existsByNameIgnoreCase(String organisationName);
}
