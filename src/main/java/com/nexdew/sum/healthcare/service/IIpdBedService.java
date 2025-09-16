package com.nexdew.sum.healthcare.service;



import com.nexdew.sum.healthcare.model.request.IpdBedRequest;
import com.nexdew.sum.healthcare.model.response.IpdBedHistoryResponse;

import java.util.Date;
import java.util.List;

public interface IIpdBedService {

    String createOrSaveIpdBedDetails(IpdBedRequest ipdBedRequest);
    List<IpdBedHistoryResponse>  getBedHistoryByIpd(String hospitalId,String ipdId);
}
