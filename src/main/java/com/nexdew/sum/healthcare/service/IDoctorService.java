package com.nexdew.sum.healthcare.service;

import com.nexdew.sum.healthcare.model.dto.AppointmentSlot;
import com.nexdew.sum.healthcare.model.dto.DoctorAppointmentDto;
import com.nexdew.sum.healthcare.model.request.*;
import com.nexdew.sum.healthcare.model.response.*;
import org.springframework.data.domain.Page;

import java.util.Date;
import java.util.List;

public interface IDoctorService {

    String createOrUpdateDoctorDoctor(CreateDoctorRequest createDoctorRequest, String doctorId,boolean createMode) ;
    Page<DoctorResponse> getListOfDoctors(BaseRequest filterRequest) ;
    DoctorDropDownDTO getDoctorById(String doctorId);
    String deleteDoctorById(String doctorId);
    List<DoctorDropDownDTO> getAllDoctors(CommonRequestParam requestParam);
    List<DoctorFeeResponse> getDoctorFees(String doctorId);
    void createDoctorFee(DoctorFeeRequest doctorFeeRequest);
    List<String> createDoctorSlots(DoctorSlotRequest doctorSlotRequests);
    List<DoctorSlotResponse> getAllSlotsOfDoctor(String doctorId);
    DoctorSlotRequest getAllSlotOfDoctor(String doctorId);
    List<AppointmentSlot> getAvailableSlots(AvailableSlotRequest availableSlotRequest);
    void deleteSlot(String doctorId, String slotId);
    DoctorAppointmentDto getAppointmentById(String id);
    Integer getAppointmentId(String hospitalId, Date date);
    DoctorDetailResponse getDoctorWithCompleteDetails(String doctorId);
    void setAsDefault(String doctorId);
    DoctorDropDownDTO getDefaultDoctor(String hospitalid);
}
