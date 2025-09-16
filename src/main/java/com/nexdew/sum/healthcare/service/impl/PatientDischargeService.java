package com.nexdew.sum.healthcare.service.impl;


import com.nexdew.sum.healthcare.model.request.PatientDischargeRequest;

public interface PatientDischargeService {

   public  String saveDischarge(PatientDischargeRequest patientDischargeRequest);
   public  String activeDischarge(String ipdId);



}
