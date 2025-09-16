package com.nexdew.sum.healthcare.util;

import com.nexdew.sum.healthcare.constants.WeekDay;
import com.nexdew.sum.healthcare.model.request.SlotRequest;

import java.util.Comparator;
import java.util.HashMap;

public class WeekdayComparator implements Comparator<SlotRequest> {

    private HashMap<WeekDay, Integer> weekDay;


    public WeekdayComparator(){
        weekDay = new HashMap<>();
        weekDay.put(WeekDay.MONDAY, 0);
        weekDay.put(WeekDay.TUESDAY, 1);
        weekDay.put(WeekDay.WEDNESDAY, 2);
        weekDay.put(WeekDay.THURSDAY, 3);
        weekDay.put(WeekDay.FRIDAY, 4);
        weekDay.put(WeekDay.SATURDAY, 5);
        weekDay.put(WeekDay.SUNDAY, 6);
    }


    @Override
    public int compare(SlotRequest o1, SlotRequest o2) {
        return weekDay.get(o1.getWeekDay()).compareTo(weekDay.get(o2.getWeekDay()));
    }
}
