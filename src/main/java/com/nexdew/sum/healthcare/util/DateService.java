package com.nexdew.sum.healthcare.util;

import com.nexdew.sum.healthcare.constants.Constant;
import com.nexdew.sum.healthcare.constants.Message;
import com.nexdew.sum.healthcare.model.dto.FinancialYear;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

@Component
@Slf4j
public class DateService {
    private static Logger logger = LoggerFactory.getLogger(DateService.class);

    /**
     * Get current date.
     *
     * @return
     */
    public Date getCurrentDate() {
        return new Date();
    }

    /**
     * Convert date to string in given format
     *
     * @param date
     * @param format
     * @return
     */
    public String toStringDate(Date date, String format) {
        DateFormat df = new SimpleDateFormat(format);
        return df.format(date);
    }

    public SimpleDateFormat toDate(String format) {
        return new SimpleDateFormat(format);
    }

    public Date stringToDate(String date, String format) {
        if (date == null) {
            return null;
        }
        SimpleDateFormat formatter = new SimpleDateFormat(format);
        try {
            return formatter.parse(date);
        } catch (ParseException e) {
            logger.error(Message.MESSAGE_EXCEPTION_OCCURRED, e);
            return null;
        }
    }

    public Date dateFormatter(Date date, String format) throws ParseException {
        DateFormat df = new SimpleDateFormat(format);
        return df.parse(toStringDate(date, format));

    }

    public Date addDays(Date date, int days) {
        if (date == null) {
            return null;
        }
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.DATE, days);
        return cal.getTime();
    }

    public  Date substractDays(Date date,int days)
    {
        if (date == null) {
            return null;
        }
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.DATE, -days);
        return cal.getTime();
    }

    public String getCurrentDateTimeString() {
        DateFormat df1 = new SimpleDateFormat("yyyy-MMM-dd HH:mm:ss");
        df1.setTimeZone(TimeZone.getTimeZone(Constant.IST_TIME_ZONE));
        return df1.format(new Date());
    }

    public Date getCurrentDateTime() {
        return new Date();
    }

    public Date addSeconds(Date date, int offset) {
        Calendar cal = Calendar.getInstance(); // gets a calendar using the
        // default time zone and locale.
        cal.setTime(date);
        cal.add(Calendar.SECOND, offset);
        return cal.getTime();
    }

    public Date addMiliSeconds(Date date, int miliSecond) {
        Calendar cal = Calendar.getInstance(); // gets a calendar using the
        // default time zone and locale.
        cal.setTime(date);
        cal.add(Calendar.MILLISECOND, miliSecond);
        return cal.getTime();
    }

    public Date subtractMilisecond(Date date, int miliSecond) {
        Calendar cal = Calendar.getInstance(); // gets a calendar using the
        // default time zone and locale.
        cal.setTime(date);
        long value = cal.getTimeInMillis() - miliSecond;
        cal.setTimeInMillis(value);
        return cal.getTime();
    }

    public Date getTodaysDate() {
        Calendar cal1 = Calendar.getInstance();
        cal1.setTimeZone(TimeZone.getTimeZone(Constant.IST_TIME_ZONE));
        cal1.set(Calendar.HOUR_OF_DAY, 0);
        cal1.set(Calendar.MINUTE, 0);
        cal1.set(Calendar.SECOND, 0);
        cal1.set(Calendar.MILLISECOND, 0);
        int month = cal1.get(Calendar.MONTH);
//		cal1.MONTH
        return cal1.getTime();
    }

    public Date getCurrentDateNew() {
        Calendar cal1 = Calendar.getInstance();
        cal1.setTimeZone(TimeZone.getTimeZone(Constant.IST_TIME_ZONE));
        cal1.add(Calendar.DATE,1);

//		cal1.MONTH
        return cal1.getTime();
    }

    public int getMonth() {
        Calendar cal1 = Calendar.getInstance();
        cal1.setTimeZone(TimeZone.getTimeZone(Constant.IST_TIME_ZONE));
        int month = cal1.get(Calendar.MONTH);
        return month;
    }

    public FinancialYear getFinancialYear() {
        int month = getMonth();
        int year = getYear();
        Date startDate = null;
        Date endDate = null;
        Date actualStart = startDate;
        Date actualEnd = endDate;
        Calendar calStart = Calendar.getInstance();
        Calendar calEnd = Calendar.getInstance();
        String financiyalYearFrom = "";
        String financiyalYearTo = "";
        if (month < 3) {
            log.info("inside  march block");
            calStart.clear();
            calStart.set(Calendar.YEAR, year - 1);
            calStart.set(Calendar.MONTH, 3);
            calStart.set(Calendar.DATE, 1);
            startDate = calStart.getTime();
            actualStart = atStartOfDay(startDate);
            calEnd.clear();
            calEnd.set(Calendar.YEAR, year);
            calEnd.set(Calendar.MONTH, 2);
            calEnd.set(Calendar.DATE, 31);
            endDate = calEnd.getTime();
            log.info("enddate:" + endDate);
            actualEnd = atEndOfDay(endDate);
            log.info("actualenddate:" + actualEnd);
            financiyalYearTo = "31-03-" + (year);
        } else {

            calStart.set(Calendar.YEAR, year);
            calStart.set(Calendar.MONTH, 3);
            calStart.set(Calendar.DATE, 1);

            startDate = calStart.getTime();
            actualStart = atStartOfDay(startDate);

            calEnd.clear();
            calEnd.set(Calendar.YEAR, year + 1);
            calEnd.set(Calendar.MONTH, 2);
            calEnd.set(Calendar.DATE, 31);
            endDate = calEnd.getTime();
            actualEnd = atEndOfDay(endDate);

        }
        return FinancialYear.builder()
                .startDate(actualStart)
                .endDate(actualEnd)
                .build();
    }

    public int getYear() {
        Calendar cal1 = Calendar.getInstance();
        cal1.setTimeZone(TimeZone.getTimeZone(Constant.IST_TIME_ZONE));
        int YEAR = cal1.get(Calendar.YEAR);
        return YEAR;
    }

    public Date getYestedayDate() {
        Calendar cal1 = Calendar.getInstance();
        cal1.setTimeZone(TimeZone.getTimeZone(Constant.IST_TIME_ZONE));
        cal1.set(Calendar.HOUR_OF_DAY, 0);
        cal1.set(Calendar.MINUTE, 0);
        cal1.set(Calendar.SECOND, 0);
        cal1.set(Calendar.MILLISECOND, 0);
        cal1.add(Calendar.DATE, -1);
//		cal1.add();
        return cal1.getTime();
    }

    public Date atStartOfDay(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    public Date atEndOfDay(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    public boolean isTodayDate(Date date) throws ParseException {
        Date todaysDate = dateFormatter(getCurrentDateTime(), "yyyy/MM/dd");
        date = dateFormatter(date, "yyyy/MM/dd");
        return todaysDate.compareTo(date) == 0;
    }

    public Long dateToTimestamp(Date date) {
        Calendar cal1 = Calendar.getInstance();
        cal1.setTime(date);
        return cal1.getTimeInMillis();
    }

    public Date timeStampToDate(Long date) {
        Calendar cal1 = Calendar.getInstance();
        cal1.setTimeInMillis(date);
        return cal1.getTime();
    }

    public Long compareDates(Date date1, Date date2) {
        Long date1Ts = dateToTimestamp(date1);
        Long date2ts = dateToTimestamp(date2);
        return date2ts - date1Ts;
    }

    public String formatDate(Date time, String dateFormat) {
        String convertedDate = null;
        if (time != null) {
            convertedDate = new SimpleDateFormat(dateFormat).format(time);
        }
        return convertedDate;
    }

    /**
     * Convert utc timezone time to local timezone.
     *
     * @param date
     * @param format
     * @param targetTimeZone
     * @return
     */
    public String utcToLocal(String date, String format, String targetTimeZone) {
        String convertedDateTime = date;
        if (targetTimeZone != null && !targetTimeZone.isEmpty() && date != null && !date.isEmpty()) {
            ZoneId localZoneId = ZoneId.of(ZoneOffset.UTC.getId());
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
            LocalDateTime localtDateAndTime = LocalDateTime.parse(date, formatter);
            ZonedDateTime dateAndTimeInSydney = ZonedDateTime.of(localtDateAndTime, localZoneId);
            ZonedDateTime utcDate = dateAndTimeInSydney.withZoneSameInstant(ZoneId.of(targetTimeZone));
            convertedDateTime = utcDate.format(formatter);
        }
        return convertedDateTime;
    }

    public String localToUTC(String date, String format, String localTimeZone) {
        String convertedDateTime = date;
        if (localTimeZone != null && !localTimeZone.isEmpty() && date != null && !date.isEmpty()) {
            ZoneId localZoneId = ZoneId.of(localTimeZone);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
            LocalDateTime localtDateAndTime = LocalDateTime.parse(date, formatter);
            ZonedDateTime dateAndTimeInUTC = ZonedDateTime.of(localtDateAndTime, localZoneId);
            ZonedDateTime utcDate = dateAndTimeInUTC.withZoneSameInstant(ZoneOffset.UTC);
            convertedDateTime = utcDate.format(formatter);
        }
        return convertedDateTime;
    }

    public Date formatDate(String date, String format) throws ParseException {
        Date convertedDate = null;
        if (date != null && !date.isEmpty()) {
            convertedDate = new SimpleDateFormat(format).parse(date);
        }
        return convertedDate;
    }

    public String getTimezoneName() {
        Calendar cal = Calendar.getInstance();
        long milliDiff = cal.get(Calendar.ZONE_OFFSET);
        // Got local offset, now loop through available timezone id(s).
        String[] ids = TimeZone.getAvailableIDs();
        String timezoneName = null;
        for (String id : ids) {
            TimeZone tz = TimeZone.getTimeZone(id);
            if (tz.getRawOffset() == milliDiff) {
                // Found a match.
                timezoneName = id;
                break;
            }
        }
        return timezoneName;
    }

    public String getUtcTime() {
        SimpleDateFormat f = new SimpleDateFormat("yyyy-MMM-dd HH:mm:ss");
        f.setTimeZone(TimeZone.getTimeZone("UTC"));
        return f.format(new Date());
    }

    public String getUtcTime(String format) {
        SimpleDateFormat f = new SimpleDateFormat(format);
        f.setTimeZone(TimeZone.getTimeZone("UTC"));
        return f.format(new Date());
    }

    public Date addHoursToJavaUtilDate(Date date, int hours, int minutes, int second) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.HOUR_OF_DAY, hours);
        calendar.add(Calendar.MINUTE, minutes);
        calendar.add(Calendar.SECOND, second);
        calendar.add(Calendar.MILLISECOND, 999);
        return calendar.getTime();
    }

    public boolean isDSTApplicable(String timeZoneName, Date date) {
        return TimeZone.getTimeZone(timeZoneName).inDaylightTime(date);
    }

    public int getDSTOffsetValue(String timeZoneName) {
        return TimeZone.getTimeZone(timeZoneName).getDSTSavings();
    }

    public String convertStringToAnotherFormat(String startDate, String dateFormat) {
        Date start = stringToDate(startDate, dateFormat);
        return formatDate(atStartOfDay(start), dateFormat);
    }

    public String convertStringToAnotherFormatEndOfDate(String endDate, String dateFormat) {
        Date end = stringToDate(endDate, dateFormat);
        return formatDate(atEndOfDay(end), dateFormat);
    }

    public LocalDateTime convertToLocalDateTimeViaInstant(Date dateToConvert) {
        return dateToConvert.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
    }


}