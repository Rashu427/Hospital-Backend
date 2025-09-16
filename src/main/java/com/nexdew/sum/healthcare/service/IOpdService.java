package com.nexdew.sum.healthcare.service;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.text.ParseException;

import com.nexdew.sum.healthcare.exception.ResourceNotFoundExeception;
import com.nexdew.sum.healthcare.model.response.*;
import org.springframework.data.domain.Page;
import com.nexdew.sum.healthcare.model.request.BaseRequest;
import com.nexdew.sum.healthcare.model.request.OpdRequest;

public interface IOpdService {

	OpdCreateResponse addOpd(OpdRequest opdRequest) throws NoSuchAlgorithmException;
	Page<OPDListResponse> getAllOpdList(BaseRequest baseRequest);
	OpdDetailsResponse getOpdDetailById(String opdId) throws ResourceNotFoundExeception;
	OpdResponse getByOpdId(String opdId);
	String deleteOpdById(String opdId);
	ByteArrayInputStream createOPDReceiptPdf(String opdId) throws IOException, ParseException;
	Integer getSequenceNumber(String hospitalId,String doctorId);
	//String  getExistingUhid(String hospitalId);
	String getOpdDoctorByPatient(String patientId, String hospitalId);


}
