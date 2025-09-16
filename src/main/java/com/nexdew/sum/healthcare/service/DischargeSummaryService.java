package com.nexdew.sum.healthcare.service;

import com.nexdew.sum.healthcare.model.request.DischargeSummaryRequest;

public interface DischargeSummaryService {

    String addDischargeSummary(DischargeSummaryRequest dischargeSummaryRequest);

    void updateDischargeSummary(DischargeSummaryRequest dischargeSummaryRequest);
}
