package com.nexdew.sum.healthcare.service;


import com.nexdew.sum.healthcare.model.request.GetLabItemRequest;
import com.nexdew.sum.healthcare.model.request.LabGetRequest;
import com.nexdew.sum.healthcare.model.request.LabItemRequestResponse;
import com.nexdew.sum.healthcare.model.request.LabRequest;
import com.nexdew.sum.healthcare.model.response.LabResponse;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public interface ILabService {
    String createLab(LabRequest labRequest);

    Page<LabResponse> getAllLabs(LabGetRequest labGetRequest);

    LabRequest getLabById(String labId);

    void deleteLab(String labId);

    String createLabItem(LabItemRequestResponse labItemRequestResponse);

    LabItemRequestResponse getLabItemById(String labItemId);

    List<LabItemRequestResponse> getAllLabItemsDropDown(GetLabItemRequest getLabItemRequest);

    Page<LabItemRequestResponse> getAllLabItems(GetLabItemRequest getLabItemRequest);

    void deleteLabItem(String labItemId);
}
