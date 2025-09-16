package com.nexdew.sum.healthcare.service;

import com.nexdew.sum.healthcare.entity.IpdBed;
import com.nexdew.sum.healthcare.entity.IpdDetail;
import com.nexdew.sum.healthcare.entity.Order;
import com.nexdew.sum.healthcare.model.dto.PatientServiceRecordDTO;
import com.nexdew.sum.healthcare.model.request.*;
import com.nexdew.sum.healthcare.model.response.*;
import org.quartz.SchedulerException;
import org.springframework.data.domain.Page;

import java.util.Date;
import java.util.List;

public interface IPatientService {

    PatientResponse getPatientById(String id);
    PatientResponse getPatientByUhid(String hospitalId,String uhid);
    String createAppointmentForPatient(AppointmentRequest appointmentRequest) throws SchedulerException;
    String cancelAppointment(CancelAppointment cancelAppointment);
    Page<AppointmentResponse> getAppointments(GetAppointmentRequest getAppointmentRequest);
    List<PatientResponse> getAllPatientByMobileNumber(PatientByMobileNumberRequest patientByMobileNumberRequest);
    Page<PatientResponse> getAllPatients(BaseRequest baseRequest);
    List<PatientDropdownResponse> getPatientForHospital(String hospitalId);
    void updatePatient(String id, PatientUpdateRequest patientUpdateRequest);
    Order addPatientService(PatientService patientService);
    String updatePatientService(PatientService patientService);
    List<PatientServiceRecordDTO> getPatientServices(PatientActiveServiceRequest patientActiveServiceRequest);
    String  getNewUhid(String hospitalId);
    List<PatientServiceRecordDTO> getAllServiceByIPD(IpdDetail ipd);
    void updatePatientRoomDetails(IpdBed bed);

    void updateExitDateForRoomService(IpdBed previousAllocatedBed, Date roomTransferDate);
}
