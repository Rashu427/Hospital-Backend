package com.nexdew.sum.healthcare.scheduler;

import com.nexdew.sum.healthcare.constants.SlotBookingEnum;
import com.nexdew.sum.healthcare.repository.OpdRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Component
@AllArgsConstructor
@Slf4j
public class AppointmentExpiryScheduler {

    private final Calendar calendar = Calendar.getInstance();

    private final OpdRepository opdRepository;

    @Scheduled(cron = "0 0 0 * * *")
    public void expireAppointmentScheduler(){
        calendar.setTime(new Date());
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);

        long millisInADay = 1000L * 60 * 60 * 24;
        Date yesterdayDate = new Date(calendar.getTime().getTime() - millisInADay);

        List<String> ids = opdRepository.getExpiryOPD(yesterdayDate);

        opdRepository.expireOpdById(ids, SlotBookingEnum.EXPIRED);

        log.info(ids.toString() + yesterdayDate);




    }

}
