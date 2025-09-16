package com.nexdew.sum.healthcare.service;

import com.nexdew.sum.healthcare.constants.PreferenceReportType;
import com.nexdew.sum.healthcare.model.request.ReportPreferenceRequest;
import com.nexdew.sum.healthcare.model.response.ReportPreferenceResponse;

import java.util.UUID;

public interface ReportPreferenceService {

    String saveReportPreference(ReportPreferenceRequest reportPreferenceRequest);
    String updateReportPreference(ReportPreferenceRequest reportPreferenceRequest);

    String deleteReportPreference(UUID reportPreferenceId);
    ReportPreferenceResponse getById(UUID id);
    ReportPreferenceResponse getByType(String hospitalId, PreferenceReportType preferenceReportType);

}
