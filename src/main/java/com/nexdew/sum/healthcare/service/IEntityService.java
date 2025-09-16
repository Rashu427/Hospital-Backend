package com.nexdew.sum.healthcare.service;


import org.springframework.data.domain.*;
import com.nexdew.sum.healthcare.entity.*;
import com.nexdew.sum.healthcare.model.request.EntityRequestDetails;

public interface IEntityService {

    public Page<EntityDetails> getListOfEntity(EntityRequestDetails details);
}
