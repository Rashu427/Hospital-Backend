package com.nexdew.sum.healthcare.service;

import com.nexdew.sum.healthcare.model.request.BaseRequest;
import com.nexdew.sum.healthcare.model.response.DashboardCardResponse;
import org.springframework.stereotype.Service;

@Service
public interface IDashboardService {
    DashboardCardResponse getOpdCollectionForDashboard(BaseRequest baseRequest);

    DashboardCardResponse getAppointmentForDashboard(BaseRequest baseRequest);

    DashboardCardResponse getLabsForDashboard(BaseRequest baseRequest);

    DashboardCardResponse getPatientAndDoctorCount(BaseRequest baseRequest);

    DashboardCardResponse getExpenseCollectionForDashboard(BaseRequest baseRequest);

    DashboardCardResponse getIPDCountForDashboard(BaseRequest baseRequest);
}
