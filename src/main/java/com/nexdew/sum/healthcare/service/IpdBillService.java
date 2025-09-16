package com.nexdew.sum.healthcare.service;

import com.nexdew.sum.healthcare.entity.IpdAgainstBillReceipt;
import com.nexdew.sum.healthcare.model.request.IpdBillRequest;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.text.ParseException;

public interface IpdBillService {

    public String saveIpdBillService(IpdBillRequest ipdBillRequest);

    ByteArrayInputStream createIPDReceiptPdf(String ipdId) throws IOException, ParseException;

    public IpdAgainstBillReceipt findIpdBillByIpdId(String ipdId);
}
