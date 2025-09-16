package com.nexdew.sum.healthcare.repository;


import com.nexdew.sum.healthcare.entity.EntityDetails;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;
@Repository
public interface EntityRepository extends PagingAndSortingRepository<EntityDetails,String> {

    Page<EntityDetails> findByNameAndEntityTypeAndEntityId(String name,String entityType,String entityId,Pageable pageable);
    Page<EntityDetails> findAllByNameAndStatus(String name,Boolean status,Pageable pageable);
}
