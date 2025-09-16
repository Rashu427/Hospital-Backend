package com.nexdew.sum.healthcare.model.response;

import com.nexdew.sum.healthcare.constants.WeekDay;
import com.nexdew.sum.healthcare.entity.DoctorSlot;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;



@Data
@NoArgsConstructor
@AllArgsConstructor
public class DoctorSlotResponse {

    private String id;

    private Integer slotDuration;

    private WeekDay weekDay;

    private String  timingStart;

    private String timingEnd;

    private String breakStart;

    private String breakEnd;

    public DoctorSlotResponse(DoctorSlot ds){
        this.id=ds.getId();
        this.slotDuration=ds.getSlotDuration();
        this.weekDay=ds.getWeekDay();
        this.timingEnd=ds.getTimingEnd();
        this.timingStart=ds.getTimingStart();
        this.breakEnd=ds.getBreakEnd();
        this.breakStart=ds.getBreakStart();
    }



}
