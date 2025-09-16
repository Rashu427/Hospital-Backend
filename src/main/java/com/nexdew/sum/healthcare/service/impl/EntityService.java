package com.nexdew.sum.healthcare.service.impl;

import com.nexdew.sum.healthcare.entity.EntityDetails;
import com.nexdew.sum.healthcare.model.request.EntityRequestDetails;
import com.nexdew.sum.healthcare.repository.EntityRepository;
import com.nexdew.sum.healthcare.service.IEntityService;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EntityService implements IEntityService {


    private final EntityRepository entityRepository;

    @Override
    public Page<EntityDetails> getListOfEntity(EntityRequestDetails details) {
    	PageRequest pagination = PageRequest.of(details.getPageNumber(), details.getPageSize());
        if (details.getSortField() != null) {
            if (details.getSortDirection().equals("asc")) {
                pagination = pagination.withSort(Sort.by(details.getSortField()).ascending());
            } else {
                pagination = pagination.withSort(Sort.by(details.getSortField()).descending());
            }
        }
        if (details.getSearchString() != null) {
        	return this.entityRepository.findAllByNameAndStatus(details.getSearchString(), true, pagination);
        }
        
        return entityRepository.findByNameAndEntityTypeAndEntityId(details.getEntityName(),details.getEntityType(),details.getEntityId(),pagination);
        
    }



}
