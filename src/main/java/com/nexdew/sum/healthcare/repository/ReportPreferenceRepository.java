package com.nexdew.sum.healthcare.repository;


import com.nexdew.sum.healthcare.constants.PreferenceReportType;
import com.nexdew.sum.healthcare.entity.ReportPreferences;

import java.util.Optional;
import java.util.UUID;

public interface ReportPreferenceRepository extends BaseRepository<ReportPreferences, UUID> {
    Optional<ReportPreferences> findByHospitalIdAndReportTypeAndStatus(String hospitalId, PreferenceReportType preferenceReportType, boolean status);
}
