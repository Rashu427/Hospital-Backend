package com.nexdew.sum.healthcare.repository;

import java.util.List;

import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

import com.nexdew.sum.healthcare.entity.Features;
import com.nexdew.sum.healthcare.entity.Permission;

@Repository
public interface PermissionRepository extends PagingAndSortingRepository<Permission, String> {

	List<Permission> findByFeatureIn(List<Features> features);
}
