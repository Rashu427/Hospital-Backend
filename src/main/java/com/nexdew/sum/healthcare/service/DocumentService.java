package com.nexdew.sum.healthcare.service;

import java.io.ByteArrayInputStream;

public interface DocumentService {

    ByteArrayInputStream createIpdConsentPdf(String ipdId);

    ByteArrayInputStream createIpdClearancePdf(String ipdId);

    ByteArrayInputStream createIPDReceiptPdf(String ipdId);

}
