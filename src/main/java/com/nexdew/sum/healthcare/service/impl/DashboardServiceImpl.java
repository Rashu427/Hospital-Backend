package com.nexdew.sum.healthcare.service.impl;

import com.nexdew.sum.healthcare.constants.IpdMode;
import com.nexdew.sum.healthcare.constants.IpdStatus;
import com.nexdew.sum.healthcare.model.dto.AmountCountDto;
import com.nexdew.sum.healthcare.model.request.BaseRequest;
import com.nexdew.sum.healthcare.model.response.DashboardCardResponse;
import com.nexdew.sum.healthcare.repository.*;
import com.nexdew.sum.healthcare.service.IDashboardService;
import com.nexdew.sum.healthcare.util.DateService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.Date;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements IDashboardService {

    private final OpdRepository opdRepository;

    private final DoctorAppointmentRepository doctorAppointmentRepository;

    private final DateService dateService;

    private final OrderItemRepository orderItemRepository;

    private final DoctorRepository doctorRepository;

    private final PatientRepository patientRepository;

    private final ExpenseRepository expenseRepository;

    private final IpdDetailRepository ipdDetailRepository;

    private static final  String DATE_FORMAT ="yyyy-MM-dd";
    @Override
    public DashboardCardResponse getOpdCollectionForDashboard(BaseRequest baseRequest) {
        setStartAndEndDateIfNotAvailable(baseRequest);
        AmountCountDto amountCountDto= opdRepository.getOpdCountAndAmount(baseRequest.getHospitalId(),dateService.stringToDate(baseRequest.getStartDate(), DATE_FORMAT),dateService.stringToDate(baseRequest.getEndDate(), DATE_FORMAT));
        return new DashboardCardResponse("OPD Summary","OPD Count",amountCountDto.getCount(),"Total Amount",amountCountDto.getAmount(),"OPD");
    }

    @Override
    public DashboardCardResponse getExpenseCollectionForDashboard(BaseRequest baseRequest) {
        setStartAndEndDateIfNotAvailable(baseRequest);
        AmountCountDto amountCountDto= expenseRepository.getExpenseCountAndAmount(baseRequest.getHospitalId(),dateService.stringToDate(baseRequest.getStartDate(), DATE_FORMAT),dateService.stringToDate(baseRequest.getEndDate(), DATE_FORMAT));
        return new DashboardCardResponse("Expense Summary","Expense Count",amountCountDto.getCount(),"Expense Amount",amountCountDto.getAmount(),"Expense");
    }

    @Override
    public DashboardCardResponse getIPDCountForDashboard(BaseRequest baseRequest) {
        setStartAndEndDateIfNotAvailable(baseRequest);
        Integer activeIPD=ipdDetailRepository.getActiveIPDCountBetweenDates(baseRequest.getHospitalId(), IpdStatus.ACTIVE, dateService.stringToDate(baseRequest.getStartDate(),DATE_FORMAT),dateService.stringToDate(baseRequest.getEndDate(),DATE_FORMAT));
        Integer dischargedIPD=ipdDetailRepository.getActiveIPDCountBetweenDates(baseRequest.getHospitalId(), IpdStatus.DISCHARGED,dateService.stringToDate(baseRequest.getStartDate(),DATE_FORMAT),dateService.stringToDate(baseRequest.getEndDate(),DATE_FORMAT));
        return new DashboardCardResponse("IPD Summary","Active IPDs",Long.valueOf(activeIPD),"Discharged Patients",Double.valueOf(dischargedIPD),"IPD");
    }

    @Override
    public DashboardCardResponse getAppointmentForDashboard(BaseRequest baseRequest) {
        setStartAndEndDateIfNotAvailable(baseRequest);
        Integer count=doctorAppointmentRepository.getAppointmentCountBetweenDates(baseRequest.getHospitalId(),dateService.stringToDate(baseRequest.getStartDate(), DATE_FORMAT),dateService.stringToDate(baseRequest.getEndDate(), DATE_FORMAT));
        Integer convertedToOpd=opdRepository.getAppointmentConvertedToOPD(baseRequest.getHospitalId(),dateService.stringToDate(baseRequest.getStartDate(), DATE_FORMAT),dateService.stringToDate(baseRequest.getEndDate(), DATE_FORMAT));
        return new DashboardCardResponse("Appointment Summary","Appointment Count",Long.valueOf(count),"Converted To OPD",Double.valueOf(convertedToOpd),"Appointment");
    }

    @Override
    public DashboardCardResponse getLabsForDashboard(BaseRequest baseRequest) {
        setStartAndEndDateIfNotAvailable(baseRequest);
        return null;
//        AmountCountDto amountCountDto= orderItemRepository.getLabsForDashboard(baseRequest.getHospitalId(),dateService.stringToDate(baseRequest.getStartDate(), DATE_FORMAT),dateService.stringToDate(baseRequest.getEndDate(), DATE_FORMAT));
//        return new DashboardCardResponse("Labs Summary","Labs Count",amountCountDto.getCount(),"Lab Collection",amountCountDto.getAmount(),"Labs");
    }

    @Override
    public DashboardCardResponse getPatientAndDoctorCount(BaseRequest baseRequest) {
        setStartAndEndDateIfNotAvailable(baseRequest);
        Integer patientCount=patientRepository.getPatientCountBetweenDates(baseRequest.getHospitalId(),dateService.stringToDate(baseRequest.getStartDate(), DATE_FORMAT),dateService.stringToDate(baseRequest.getEndDate(), DATE_FORMAT));
        Integer doctorCount=doctorRepository.getDoctorConvertedToOPD(baseRequest.getHospitalId(),dateService.stringToDate(baseRequest.getStartDate(), DATE_FORMAT),dateService.stringToDate(baseRequest.getEndDate(), DATE_FORMAT));
        return new DashboardCardResponse("Doctor and Patient Summary","Patient Count",Long.valueOf(patientCount),"Doctor Count",Double.valueOf(doctorCount),"DOCTOR_PATIENT");

    }



    public void setStartAndEndDateIfNotAvailable(BaseRequest baseRequest){
        if(ObjectUtils.isEmpty(baseRequest.getStartDate()) ){
            Date startDate = dateService.atStartOfDay(new Date());
            baseRequest.setStartDate(dateService.formatDate(startDate, DATE_FORMAT));
        }
        else{
            baseRequest.setStartDate(dateService.convertStringToAnotherFormat(baseRequest.getStartDate(), DATE_FORMAT));
        }
        if(ObjectUtils.isEmpty(baseRequest.getEndDate()) ){
            Date endDate = dateService.addDays(dateService.atStartOfDay(new Date()),1);
            baseRequest.setEndDate(dateService.formatDate(endDate, DATE_FORMAT));
        }
        else{
            baseRequest.setEndDate(dateService.convertStringToAnotherFormatEndOfDate(baseRequest.getEndDate(), DATE_FORMAT));
        }
    }

}
