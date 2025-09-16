package com.nexdew.sum.healthcare.service.impl;
import com.nexdew.sum.healthcare.constants.Message;
import com.nexdew.sum.healthcare.constants.PreferenceReportType;
import com.nexdew.sum.healthcare.entity.Branch;
import com.nexdew.sum.healthcare.entity.Doctor;
import com.nexdew.sum.healthcare.entity.ReportPreferences;
import com.nexdew.sum.healthcare.exception.ResourceNotFoundExeception;
import com.nexdew.sum.healthcare.model.request.ReportPreferenceRequest;
import com.nexdew.sum.healthcare.model.response.DoctorDropDownDTO;
import com.nexdew.sum.healthcare.model.response.ReportPreferenceResponse;
import com.nexdew.sum.healthcare.repository.BranchRepository;
import com.nexdew.sum.healthcare.repository.ReportPreferenceRepository;
import com.nexdew.sum.healthcare.service.ReportPreferenceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportPreferenceServiceImpl implements ReportPreferenceService {

    private final ReportPreferenceRepository reportPreferenceRepository;
    private final BranchRepository branchRepository;

    @Transactional
    @Override
    public String saveReportPreference(ReportPreferenceRequest reportPreferenceRequest) {
        Branch hospital = branchRepository.findById(reportPreferenceRequest.getHospitalId()).orElseThrow(() -> new ResourceNotFoundExeception(Message.NO_HOSPITAL_EXIST));
        ReportPreferences reportPreferences = ReportPreferences.builder()
                .reportName(reportPreferenceRequest.getReportName())
                .reportType(reportPreferenceRequest.getReportType())
                .headerVisible(reportPreferenceRequest.isHeaderVisible())
                .customStyling(reportPreferenceRequest.isCustomStyling())
                .marginBottom(reportPreferenceRequest.getMarginBottom())
                .marginLeft(reportPreferenceRequest.getMarginLeft())
                .marginRight(reportPreferenceRequest.getMarginRight())
                .marginTop(reportPreferenceRequest.getMarginTop())
                .measuringUnit(reportPreferenceRequest.getMeasuringUnit())
                .hospital(hospital)
                .build();
        reportPreferenceRepository.save(reportPreferences);

        return "saved";
    }

    @Transactional
    @Override
    public String updateReportPreference(ReportPreferenceRequest reportPreferenceRequest) {
        Optional<ReportPreferences> optionalReportPreferences = reportPreferenceRepository.findById(reportPreferenceRequest.getId());
        if (optionalReportPreferences.isEmpty()) {
            throw new ResourceNotFoundExeception(Message.INVALID_DETAILS);
        }

        ReportPreferences reportPreferences = optionalReportPreferences.get();
        reportPreferences.setReportType(reportPreferenceRequest.getReportType());
        reportPreferences.setReportName(reportPreferenceRequest.getReportName());
        reportPreferences.setHeaderVisible(reportPreferenceRequest.isHeaderVisible());
        reportPreferences.setMarginBottom(reportPreferenceRequest.getMarginBottom());
        reportPreferences.setMarginRight(reportPreferenceRequest.getMarginRight());
        reportPreferences.setMarginLeft(reportPreferenceRequest.getMarginLeft());
        reportPreferences.setMarginTop(reportPreferenceRequest.getMarginTop());
        reportPreferences.setMeasuringUnit(reportPreferenceRequest.getMeasuringUnit());
        reportPreferences.setCustomStyling(reportPreferenceRequest.isCustomStyling());
        reportPreferenceRepository.save(reportPreferences);
        return "updated";
    }

    @Transactional
    @Override
    public String deleteReportPreference(UUID reportPreferenceId) {
        Optional<ReportPreferences> optionalReportPreferences = reportPreferenceRepository.findById(reportPreferenceId);
        if (optionalReportPreferences.isEmpty()) {
            throw new ResourceNotFoundExeception(Message.INVALID_DETAILS);
        }
        ReportPreferences reportPreferences=optionalReportPreferences.get();
        reportPreferenceRepository.delete(reportPreferences);
        return null;
    }

    @Override
    public ReportPreferenceResponse getById(UUID id) {
        Optional<ReportPreferences> optionalReportPreferences = reportPreferenceRepository.findById(id);
        if (optionalReportPreferences.isPresent()) {
           ReportPreferences reportPreferences=optionalReportPreferences.get();
            return new ReportPreferenceResponse(reportPreferences);
        }

        throw new ResourceNotFoundExeception("Report Preferences Details for this id does not exists");

    }

    @Override
    public ReportPreferenceResponse getByType(String hospitalId, PreferenceReportType preferenceReportType) {
        Optional<ReportPreferences> optionalReportPreferences = reportPreferenceRepository.findByHospitalIdAndReportTypeAndStatus(hospitalId, preferenceReportType, Boolean.TRUE);
        if (optionalReportPreferences.isPresent()) {
            ReportPreferences reportPreferences=optionalReportPreferences.get();
            return new ReportPreferenceResponse(optionalReportPreferences.get());
        }
        return null;
    }


}
