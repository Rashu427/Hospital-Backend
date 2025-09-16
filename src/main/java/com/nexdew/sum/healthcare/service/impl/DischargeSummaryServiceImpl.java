package com.nexdew.sum.healthcare.service.impl;

import com.nexdew.sum.healthcare.constants.Message;
import com.nexdew.sum.healthcare.entity.*;
import com.nexdew.sum.healthcare.exception.EntityAlreadyExistsException;
import com.nexdew.sum.healthcare.exception.ResourceNotFoundExeception;
import com.nexdew.sum.healthcare.model.request.DischargeSummaryMedicinesRequest;
import com.nexdew.sum.healthcare.model.request.DischargeSummaryRequest;
import com.nexdew.sum.healthcare.repository.*;
import com.nexdew.sum.healthcare.service.DischargeSummaryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class DischargeSummaryServiceImpl implements DischargeSummaryService {

    private final DischargeSummaryRepository dischargeSummaryRepository;
    private final DischargeSummaryMedRepository dischargeSummaryMedRepository;
    private final IpdDetailRepository ipdDetailRepository;
    private final DoctorRepository doctorRepository;
    private final BranchRepository branchRepository;
    private final MedicineMasterRepository medMasterRepository;

    @Transactional
    @Override
    public String addDischargeSummary(DischargeSummaryRequest dischargeSummaryRequest) {
        IpdDetail ipdDetail = ipdDetailRepository.findById(dischargeSummaryRequest.getIpdDetailId()).orElseThrow(() -> new ResourceNotFoundExeception(Message.IPD_DOES_NOT_EXIST));
        Doctor doctor = doctorRepository.findById(dischargeSummaryRequest.getDoctorId()).orElseThrow(() -> new ResourceNotFoundExeception(Message.DOCTOR_NOT_EXIST));
        Branch hospital = branchRepository.findById(dischargeSummaryRequest.getHospitalId()).orElseThrow(() -> new ResourceNotFoundExeception(Message.NO_HOSPITAL_EXIST));

        DischargeSummary dischargeSummary = createDischargeSummaryService(dischargeSummaryRequest);
        createMedicineDetailForSummary(dischargeSummary, dischargeSummaryRequest.getDischargeSummaryMedicines());
        return "ADDED";
    }

    @Transactional
    @Override
    public void updateDischargeSummary(DischargeSummaryRequest dischargeSummaryRequest) {
        Optional<DischargeSummary> optionalDischargeSummary = dischargeSummaryRepository.findById(dischargeSummaryRequest.getId());
        if (optionalDischargeSummary.isEmpty()) {
            throw new ResourceNotFoundExeception(Message.INVALID_DISCHARGE_SUMMARY);
        }
        DischargeSummary dischargeSummary = optionalDischargeSummary.get();
        dischargeSummary.setAdviceOnDischarge(dischargeSummaryRequest.getAdviceOnDischarge());
        dischargeSummary.setConditionAtDischarge(dischargeSummaryRequest.getConditionAtDischarge());
        dischargeSummary.setAllergy(dischargeSummaryRequest.getAllergy());
        dischargeSummary.setChest(dischargeSummaryRequest.getChest());
        dischargeSummary.setCns(dischargeSummaryRequest.getCns());
        dischargeSummary.setBloodPressure(dischargeSummaryRequest.getBloodPressure());
        dischargeSummary.setChiefComplaints(dischargeSummary.getChiefComplaints());
        dischargeSummary.setCourseInHospital(dischargeSummaryRequest.getCourseInHospital());
        dischargeSummary.setDiagnosis(dischargeSummaryRequest.getDiagnosis());
        dischargeSummary.setDiet(dischargeSummaryRequest.getDiet());
        dischargeSummary.setDrugHistory(dischargeSummaryRequest.getDrugHistory());
        dischargeSummary.setCvs(dischargeSummary.getCvs());
        dischargeSummary.setEmergencyContactNo(dischargeSummaryRequest.getEmergencyContactNo());
        dischargeSummary.setFollowUp(dischargeSummary.getFollowUp());
        dischargeSummary.setFollowUpDate(dischargeSummaryRequest.getFollowUpDate());
        dischargeSummary.setFamilyHistory(dischargeSummaryRequest.getFamilyHistory());
        dischargeSummary.setGeneralCondition(dischargeSummaryRequest.getGeneralCondition());
        dischargeSummary.setInvestigations(dischargeSummaryRequest.getInvestigations());
        dischargeSummary.setMedicalPastHistory(dischargeSummaryRequest.getMedicalPastHistory());
        dischargeSummary.setObstetricalHistory(dischargeSummaryRequest.getObstetricalHistory());
        dischargeSummary.setOperativeFindings(dischargeSummaryRequest.getOperativeFindings());
        dischargeSummary.setPhysicalActivity(dischargeSummaryRequest.getPhysicalActivity());
        dischargeSummary.setPresentHistory(dischargeSummaryRequest.getPresentHistory());
        dischargeSummary.setPulse(dischargeSummaryRequest.getPulse());
        dischargeSummary.setRespRate(dischargeSummaryRequest.getRespRate());
        dischargeSummary.setProcedures(dischargeSummaryRequest.getProcedures());
        dischargeSummary.setSignificantFindings(dischargeSummaryRequest.getSignificantFindings());
        dischargeSummary.setSurgicalPastHistory(dischargeSummaryRequest.getSurgicalPastHistory());
        dischargeSummary.setGeneralCondition(dischargeSummaryRequest.getGeneralCondition());
        dischargeSummary.setTemperature(dischargeSummaryRequest.getTemperature());
        dischargeSummary.setWeightOnAdmission(dischargeSummaryRequest.getWeightOnAdmission());
        dischargeSummary.setWeightOnDischarge(dischargeSummaryRequest.getWeightOnDischarge());
        dischargeSummary.setWhenToObtainUrgentCare(dischargeSummaryRequest.getWhenToObtainUrgentCare());
        dischargeSummary.setAllergy(dischargeSummaryRequest.getAllergy());
        dischargeSummary.setDiagnosis(dischargeSummaryRequest.getDiagnosis());
        dischargeSummaryRepository.save(dischargeSummary);
        createMedicineDetailForSummary(dischargeSummary,dischargeSummaryRequest.getDischargeSummaryMedicines());
        deleteMedicinesById(dischargeSummary);
    }

    @Transactional
    private DischargeSummary createDischargeSummaryService(DischargeSummaryRequest dischargeSummaryRequest) {
        //TODO: check logic and lifecycle for orderStatus
        Optional<DischargeSummary> optionalDischargeSummary=dischargeSummaryRepository.findByIpdDetailsId(dischargeSummaryRequest.getIpdDetailId());
        if(optionalDischargeSummary.isPresent())
        {
            throw  new EntityAlreadyExistsException(Message.DISCHARGE_SUMMARY_ALREADY_EXISTS);

        }
        dischargeSummaryRequest.setId(UUID.randomUUID());
        DischargeSummary order = new DischargeSummary(dischargeSummaryRequest);
        return dischargeSummaryRepository.save(order);
    }

    @Transactional
    private void deleteMedicinesById(DischargeSummary dischargeSummary)
    {
      dischargeSummaryMedRepository.deleteByDisId(dischargeSummary.getId());

    }

    @Transactional
    public void createMedicineDetailForSummary(DischargeSummary dischargeSummary, List<DischargeSummaryMedicinesRequest> paymentInfo) {
        if (paymentInfo != null && !paymentInfo.isEmpty()) {

            List<DischargeSummaryMedicine> transactions = new ArrayList<>();
            paymentInfo.forEach(obj ->
                    transactions.add
                            (DischargeSummaryMedicine.builder()
                                    .medicineId(obj.getMedicineId())
                                    .dosage(obj.getDosageId()!=null ? new ControlUnit(obj.getDosageId()) : null)
                                    .when_(obj.getWhenId()!=null ? new ControlUnit(obj.getWhenId()):null)
                                    .notes(obj.getNotes())
                                    .frequency(obj.getFrequencyId() !=null ? new ControlUnit(obj.getFrequencyId()) :null)
                                    .days(obj.getDays())
                                    .status(true)
                                    .dischargeSummary(dischargeSummary).build())
            );
            dischargeSummaryMedRepository.saveAll(transactions);
        }
    }


}
