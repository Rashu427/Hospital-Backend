package com.nexdew.sum.healthcare.service;


import com.nexdew.sum.healthcare.model.dto.IpdBill;
import com.nexdew.sum.healthcare.model.request.*;
import com.nexdew.sum.healthcare.model.response.*;

import org.springframework.data.domain.Page;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.text.ParseException;
import java.util.List;
import java.util.Optional;


public interface IIpdService {

    String createOrUpdateIpd(IpdRequest ipdRequest, String ipdId);

    ByteArrayInputStream createIpdConsentPdf(String ipdId) throws IOException, ParseException;

    ByteArrayInputStream createIPDReceiptPdf(String ipdId) throws IOException, ParseException;

    String getMaxIpdNumber(String id);

    ByteArrayInputStream createIpdBillDetailPdf(String ipdId) throws IOException, ParseException;

    Page<IpdDetailResponse> getIpdDetails(IpdFindRequest baseRequest);

    IpdResponseDetails getAllByIpdId(String ipdId);

    Double calculateTotalBillForIpd(String ipdDetailId);

    ByteArrayInputStream createLabelPdf(String ipdId) throws IOException, ParseException;

    IpdResponse getIpdResponse(String ipdId);

    String depositAdvance(IpdAdvanceDepositRequest ipdAdvanceDepositRequest);

    BillEstimateResponse getEstimateBill(String id, Optional<String> startDate, Optional<String> endDate);
    List<TPADropDownDTO> getAllTPA(CommonRequestParam requestParam);

    BillEstimateResponse getAllServices(String id);

    String createInvoice(IpdBill ipdBill);
}
