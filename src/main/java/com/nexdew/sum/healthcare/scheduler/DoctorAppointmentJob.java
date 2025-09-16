package com.nexdew.sum.healthcare.scheduler;

import com.nexdew.sum.healthcare.constants.SlotBookingEnum;
import com.nexdew.sum.healthcare.repository.DoctorAppointmentRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.scheduling.quartz.QuartzJobBean;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@AllArgsConstructor
public class DoctorAppointmentJob extends QuartzJobBean {

    private final DoctorAppointmentRepository doctorAppointmentRepository;

    @Override
    protected void executeInternal(JobExecutionContext context) throws JobExecutionException {
        JobDataMap jobDataMap = context.getMergedJobDataMap();
        String  id = jobDataMap.getString("appointmentId");
        doctorAppointmentRepository.updateAppointmentStatus(id, SlotBookingEnum.EXPIRED);
        log.info("Appointment expired for id:  " + id);
    }
}
