package com.nexdew.sum.healthcare.scheduler;

import com.nexdew.sum.healthcare.entity.DoctorAppointment;
import org.quartz.*;
import org.springframework.stereotype.Service;
import java.util.Date;


import static org.quartz.JobBuilder.newJob;

@Service
public class SchedulerService {

    public JobDetail buildJobDetail(DoctorAppointment doctorAppointment){
        JobDataMap jobDataMap = new JobDataMap();
        jobDataMap.put("appointmentId", doctorAppointment.getId());
        return newJob(DoctorAppointmentJob.class)
                .usingJobData(jobDataMap)
                .withIdentity(doctorAppointment.getId(), "jobs")
                .withDescription("Doctor Appointment job")
                .storeDurably()
                .build();
    }

    public Trigger buildTrigger(JobDetail jobDetail, Date startAt){
        return TriggerBuilder.newTrigger()
                .forJob(jobDetail)
                .withIdentity(jobDetail.getKey().getName(), "triggers")
                .withDescription("Job Trigger")
                .startAt(startAt)
                .withSchedule(SimpleScheduleBuilder.simpleSchedule().withMisfireHandlingInstructionFireNow())
                .build();
    }

}
