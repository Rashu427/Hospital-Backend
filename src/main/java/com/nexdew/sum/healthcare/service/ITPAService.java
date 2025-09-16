package com.nexdew.sum.healthcare.service;

import com.amazonaws.services.accessanalyzer.model.ResourceNotFoundException;
import com.nexdew.sum.healthcare.model.request.CreateTPARequest;
import com.nexdew.sum.healthcare.model.request.TpagetRequest;
import com.nexdew.sum.healthcare.model.response.TPAResponse;
import org.springframework.data.domain.Page;

public interface ITPAService {

    String createOrUpdateTPA(CreateTPARequest createTPARequest, String tpaId, boolean createMode);
    String deleteTpaById(String tpaId);
    Page<TPAResponse> getAllTpas(TpagetRequest baseRequest);

    TPAResponse getTpaById(String tpaId) throws ResourceNotFoundException;

}
