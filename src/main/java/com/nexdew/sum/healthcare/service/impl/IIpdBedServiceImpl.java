package com.nexdew.sum.healthcare.service.impl;

import com.nexdew.sum.healthcare.constants.BedStatus;
import com.nexdew.sum.healthcare.constants.IpdServiceType;
import com.nexdew.sum.healthcare.constants.Message;
import com.nexdew.sum.healthcare.constants.PatientServiceMode;
import com.nexdew.sum.healthcare.constants.PatientServiceType;
import com.nexdew.sum.healthcare.entity.*;

import com.nexdew.sum.healthcare.exception.EntityAlreadyExistsException;
import com.nexdew.sum.healthcare.exception.ResourceNotFoundExeception;
import com.nexdew.sum.healthcare.model.request.IpdBedRequest;
import com.nexdew.sum.healthcare.model.request.PatientService;
import com.nexdew.sum.healthcare.model.request.PatientServiceDetail;
import com.nexdew.sum.healthcare.model.response.IpdBedHistoryResponse;
import com.nexdew.sum.healthcare.model.response.ServiceMasterResponse;
import com.nexdew.sum.healthcare.repository.*;
import com.nexdew.sum.healthcare.service.IIpdBedService;
import com.nexdew.sum.healthcare.service.IPatientService;
import com.nexdew.sum.healthcare.util.DateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class IIpdBedServiceImpl implements IIpdBedService {

    private final DateService dateService;
    private final IpdBedRepository ipdBedRepository;
    private final IpdDetailRepository ipdDetailRepository;
    private final BedRepository bedRepository;
    private final IpdServiceRepository ipdServiceRepository;
    private final IPatientService patientService;
    private final ServiceRepository serviceRepository;



    @Override
    public List<IpdBedHistoryResponse> getBedHistoryByIpd(String hospitalId, String ipdId) {

        List<IpdBedHistoryResponse> ipdBedHistoryResponseList = ipdBedRepository.getBedHistoryByIpdId(hospitalId,
                ipdId);
        if (ipdBedHistoryResponseList == null) {
            throw new ResourceNotFoundExeception(Message.BED_HISTORY_UNAVAILABLE);
        }
        return ipdBedHistoryResponseList;
    }

    @Override
    @Transactional
    public String createOrSaveIpdBedDetails(IpdBedRequest ipdBedRequest) {
        IpdDetail ipdDetail = ipdDetailRepository.findById(ipdBedRequest.getIpdId())
                .orElseThrow(() -> new ResourceNotFoundExeception(Message.INVALID_IPD_DETAILS));
        Bed currentBed = bedRepository.findById(ipdBedRequest.getCurrentBedId())
                .orElseThrow(() -> new ResourceNotFoundExeception(Message.BED_NOT_EXISTS));

        Bed newBed = bedRepository.findById(ipdBedRequest.getNewBedId())
                .orElseThrow(() -> new ResourceNotFoundExeception(Message.BED_NOT_EXISTS));

        Date ipdAdmitDate = ipdDetail.getRegDateTime();
        Date roomTransferDate = ipdBedRequest.getRoomTransferDate();

        if (roomTransferDate.before(ipdAdmitDate)) {
            throw new ResourceNotFoundExeception(Message.INVALID_ROOMTRANSFER_DATE);
        }

        updateBedExitDateAndGetIdWithCheck(ipdDetail.getId(), ipdBedRequest.getRoomTransferDate());
//        ipdBedRepository.updateExitDate(ipdBed, dateService.getCurrentDateTime());

        bedRepository.updateBedStatus(BedStatus.AVAILABLE, currentBed.getId());
        IpdBed roomTransfer = IpdBed.builder()
                .id(UUID.randomUUID().toString())
                .bookDate(ipdBedRequest.getRoomTransferDate())
                .ward(newBed.getRoom().getWard())
                .patient(ipdDetail.getPatient())
                .ipdDetail(ipdDetail)
                .room(newBed.getRoom())
                .organisation(ipdDetail.getHospital().getOrganisation())
                .bed(newBed)
                .dayCharge(newBed.getRoom().getCharges())
                .hospital(ipdDetail.getHospital())
                .status(true)
                .build();
        ipdBedRepository.save(roomTransfer);
        bedRepository.updateBedStatus(BedStatus.BOOKED, newBed.getId());
        saveBedDetails(ipdBedRequest);
        ipdDetail.setBedDetails(roomTransfer.getWard().getValue() + "," + roomTransfer.getRoom().getRoomNumber() + ","
                + roomTransfer.getBed().getBedNumber());
        ipdDetailRepository.save(ipdDetail);

        addPatientService(ipdDetail, roomTransfer);

        return "Bed Allocation Successful";
    }

    @Transactional
    public void saveBedDetails(IpdBedRequest ipdBedDto) {
        Bed newBed = bedRepository.findById(ipdBedDto.getNewBedId())
                .orElseThrow(() -> new ResourceNotFoundExeception(Message.BED_NOT_EXISTS));
        IpdServiceRecord ipdServiceRecord = IpdServiceRecord.builder().id(UUID.randomUUID().toString())
                .entityId(ipdBedDto.getNewBedId())
                .startDate(new Date())
                .frequency(0).defaultService(false)
                .status(true)
                .charges(newBed.getRoom().getCharges())
                .ipdDetail(IpdDetail.builder().id(ipdBedDto.getIpdId()).build())
                .ipdServiceType(IpdServiceType.valueOf(IpdServiceType.ROOMDETAIL.name()))
                .build();
        ipdServiceRepository.save(ipdServiceRecord);
    }

    @Transactional
    private void addPatientService(IpdDetail ipd, IpdBed ipdBed) {
        List<ServiceMasterResponse> serviceMasterListRoomDep = serviceRepository.findByServiceTypeAndStatusTrue(ipd.getHospital().getId(), PatientServiceType.ROOM_DETAIL);
        if (serviceMasterListRoomDep.size() <= 0) {
            throw new ResourceNotFoundExeception("No master data for Room Allotment is there to create ipd.");
        }
        ServiceMasterResponse serviceMasterIpdRoomDep = serviceMasterListRoomDep.get(Integer.valueOf(0));
   
         List<PatientServiceDetail> patientServiceDetailList = new ArrayList<>();
        patientServiceDetailList.add(PatientServiceDetail.builder()
                .opdId(null)
                .ipdId(ipd.getId())
                .patientServiceType(PatientServiceType.ROOM_DETAIL)
                .recurring(Boolean.TRUE)
                .qty(Integer.valueOf(1))
                .doctorId(ipd.getDoctor().getId())
                .entityId(ipdBed.getId())
                .charges(ipdBed.getRoom().getCharges())
                .defaultService(Boolean.TRUE)
                .departmentId(serviceMasterIpdRoomDep.getDepartmentId())
                .endDate(null)
                .procedureName(serviceMasterIpdRoomDep.getServiceName())
                .discountAuthority(null)
                .discount(Double.valueOf(0))
                .startDate(ipd.getRegDateTime())
                .build());
    

        PatientService patientServiceRequest = PatientService.builder()
                .patientServiceMode(PatientServiceMode.IPD)
                .opdId(null)
                .ipdId(ipd.getId())
                .patientId(ipd.getPatient().getId())
                .hospitalId(ipd.getHospital().getId())
                .organisationId(ipd.getHospital().getOrganisation().getId())
                .patientServiceDetailList(patientServiceDetailList)
                .paymentInfo(null)
                .build();

        patientService.addPatientService(patientServiceRequest);
    }

    @Transactional
    private String updateBedExitDateAndGetIdWithCheck(String ipdDetailsId, Date roomTransferDate) {
        log.info("inside exit date method");
        IpdBed previousAllocatedBed = ipdBedRepository.findByIpdDetailIdAndExitDateNullAndStatusTrue(ipdDetailsId)
                .orElseThrow(() -> new EntityAlreadyExistsException(Message.BED_NOT_ALLOTED));
        ipdBedRepository.updateExitDate(previousAllocatedBed.getId(), roomTransferDate);
        patientService.updateExitDateForRoomService(previousAllocatedBed, roomTransferDate);
        Date preDate = previousAllocatedBed.getBookDate();
        if (roomTransferDate.before(preDate)) {
            throw new ResourceNotFoundExeception(Message.INVALID_ROOMTRANSFER_DATE);
        }
        return previousAllocatedBed.getBed().getId();
    }

}
