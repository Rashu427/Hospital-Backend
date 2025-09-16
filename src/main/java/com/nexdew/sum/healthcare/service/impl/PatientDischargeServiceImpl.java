package com.nexdew.sum.healthcare.service.impl;

import com.nexdew.sum.healthcare.constants.*;
import com.nexdew.sum.healthcare.entity.*;
import com.nexdew.sum.healthcare.exception.EntityAlreadyExistsException;
import com.nexdew.sum.healthcare.exception.ResourceNotFoundExeception;
import com.nexdew.sum.healthcare.model.request.PatientDischargeRequest;
import com.nexdew.sum.healthcare.model.response.BillEstimateResponse;
import com.nexdew.sum.healthcare.repository.*;
import com.nexdew.sum.healthcare.util.HealthCareUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Component
public class PatientDischargeServiceImpl implements PatientDischargeService {
    private final RoomRepository roomRepository;
    private final ControlUnitRepository controlUnitRepository;
    private final BedRepository bedRepository;
    private final IpdDetailRepository ipdDetailRepository;
    private final PatientDischargeRepository patientDischargeRepository;
    private final PatientRepository patientRepository;
    private  final PatientServiceRepository patientServiceRepository;
    private final IpdService ipdService;
    private final IpdBedRepository ipdBedRepository;

    @Override
    @Transactional
    public String saveDischarge(PatientDischargeRequest patientDischargeRequest) {
        String uniqueDischargeId = UUID.randomUUID().toString();
        Patient patient = patientRepository.findById(patientDischargeRequest.getPatientId()).orElseThrow(() -> new ResourceNotFoundExeception(Message.PATIENT_NOT_EXIST));
        Room room = roomRepository.findById(patientDischargeRequest.getRoomId()).orElseThrow(() -> new ResourceNotFoundExeception(Message.ROOM_NOT_EXISTS));
        ControlUnit ward = controlUnitRepository.findById(patientDischargeRequest.getWardId()).orElseThrow(() -> new ResourceNotFoundExeception(Message.WARD_NOT_EXIST));
        Bed bed = bedRepository.findById(patientDischargeRequest.getBedId()).orElseThrow(() -> new ResourceNotFoundExeception(Message.BED_DOES_NOT_EXIST));
        IpdDetail ipdDetail = ipdDetailRepository.findById(patientDischargeRequest.getIpdId()).orElseThrow(() -> new ResourceNotFoundExeception(Message.IPD_DOES_NOT_EXIST));
        BillEstimateResponse billEstimateResponse = ipdService.getEstimateBill(ipdDetail.getId(), Optional.of(""), Optional.of(""));
        Double estimatedAmount = billEstimateResponse.getEstimatedAmount();
        PatientDischarge patientDischarge = PatientDischarge.builder()
                .id(uniqueDischargeId)
                .patient(patient)
                .bed(bed)
                .room(room)
                .dischargeDate(patientDischargeRequest.getDischargeDate())
                .dischargeMode(patientDischargeRequest.getDischargeMode())
                .conditionAtDischarge(patientDischargeRequest.getConditionAtDischarge())
                .estimatedBillAmount(HealthCareUtils.formatAmount(estimatedAmount))
                .ward(ward)
                .status(Boolean.TRUE)
                .ipdDetails(ipdDetail)
                .build();
        patientDischargeRepository.save(patientDischarge);
        log.info("Patient Discharge Record created");
        bedRepository.updateBedStatus(BedStatus.AVAILABLE, patientDischargeRequest.getBedId());
        ipdDetailRepository.updateIpdStatus(IpdStatus.DISCHARGED, ipdDetail.getId());
        log.info("Updated bed status to Available and ipd details mode to discharge");
        updateBedExitDateAndGetId(patientDischarge);
        patientServiceRepository.updatePatientServiceStatus(ipdDetail.getId(),ServiceStatus.INACTIVE);
        log.info("end date updated");
        updatePatientServiceDetail(patientDischargeRequest);
        return patientDischarge.getId();
    }

    @Transactional
    @Override
    public String activeDischarge(String ipdId) {
        IpdDetail ipdDetail = ipdDetailRepository.findById(ipdId).orElseThrow(() -> new ResourceNotFoundExeception(Message.IPD_DOES_NOT_EXIST));
       Optional<PatientDischarge> optionalPatientDischarge=patientDischargeRepository.findByIpdDetailsIdAndStatus(ipdDetail.getId(),Boolean.valueOf(true));
       if(optionalPatientDischarge.isPresent())
       {
           PatientDischarge patientDischarge=optionalPatientDischarge.get();
           patientDischargeRepository.updateDischargeStatus(patientDischarge.getId());
           ipdDetailRepository.updateIpdStatus(IpdStatus.ACTIVE, ipdDetail.getId());

           patientServiceRepository.updatePatientServiceStatus(ipdDetail.getId(),ServiceStatus.ACTIVE);
           updateBedDetailsActive(ipdDetail);

       }
        return null;
    }

    @Transactional
    private void updateBedExitDateAndGetId(PatientDischarge discharge) {
        IpdBed previousAllotedBed = ipdBedRepository.findByIpdDetailIdAndExitDateNullAndStatusTrue(discharge.getIpdDetails().getId()).orElseThrow(() -> new EntityAlreadyExistsException(Message.BED_NOT_ALLOTED));
        ipdBedRepository.updateExitDate(previousAllotedBed.getId(), discharge.getDischargeDate());
    }

    public void updatePatientServiceDetail(PatientDischargeRequest patientDischargeRequest)
    {
        PatientServiceRecord patientServiceRecord=patientServiceRepository.findByIpdDetailIdAndPatientServiceTypeAndEndDateNull(patientDischargeRequest.getIpdId(), PatientServiceType.ROOM_DETAIL).get();
        patientServiceRepository.updateEndDate(patientServiceRecord.getId(), patientDischargeRequest.getDischargeDate());

    }

    @Transactional
    private void updateBedDetailsActive(IpdDetail ipdDetail)
    {
        List<IpdBed> ipdBedList=ipdBedRepository.findByIpdDetailIdOrderByBookDateDesc(ipdDetail.getId());
        if(ipdBedList!=null)
        {
            IpdBed ipdBed = ipdBedList.get(0);
            ipdBedRepository.updateExitDate(ipdBed.getId(), null);
            bedRepository.updateBedStatus(BedStatus.BOOKED, ipdBed.getBed().getId());

            // update patient service record end-date
            PatientServiceRecord patientServiceRecord = patientServiceRepository.findByEntityId(ipdBed.getId());
            patientServiceRepository.updateEndDate(patientServiceRecord.getId(), null);
        }
    }

}
