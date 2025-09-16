package com.nexdew.sum.healthcare.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

import com.nexdew.sum.healthcare.entity.DoctorSlot;
import com.nexdew.sum.healthcare.entity.Organisation;
import com.nexdew.sum.healthcare.entity.Patient;
import com.nexdew.sum.healthcare.entity.User;
import com.nexdew.sum.healthcare.model.dto.AppointmentSlot;
import com.nexdew.sum.healthcare.model.dto.FinancialYear;
import com.nexdew.sum.healthcare.model.response.AppointmentResponse;
import com.nexdew.sum.healthcare.service.impl.QrCodeServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;


//@NoArgsConstructor
public class HealthCareUtils {


    //    private  final DateService dateService;
    private HealthCareUtils() {

    }


    public static String createUniqueId(String input) {
        String sha256Hash = null;
        try {
            sha256Hash = sha256(input);
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
        String uuid = addHyphen(sha256Hash, 9);
        uuid = addHyphen(uuid, 14);
        uuid = addHyphen(uuid, 19);
        uuid = addHyphen(uuid, 24);
        uuid = uuid.substring(0, 36);
        return uuid;
    }

    public static String addHyphen(String str, int position) {
        int len = str.length();
        char[] updatedArr = new char[len + 1];
        str.getChars(0, position, updatedArr, 0);
        updatedArr[position] = '-';
        str.getChars(position, len, updatedArr, position + 1);
        return new String(updatedArr);
    }

    public static String sha256(final String base) throws NoSuchAlgorithmException {
        final MessageDigest digest = MessageDigest.getInstance("SHA-256");
        final byte[] hash = digest.digest(base.getBytes(StandardCharsets.UTF_8));
        final StringBuilder hexString = new StringBuilder();
        for (byte b : hash) {
            final String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1)
                hexString.append('0');
            hexString.append(hex);
        }
        return hexString.toString();
    }

    public static Boolean validateDate(String date) {
        try {
            String[] time = date.split(":");
            if (time.length > 2) return false;

        } catch (Exception e) {
            return false;
        }
        return true;
    }

    public static Boolean isBefore(String before, String after) {
        try {
            String[] beforeTime = before.split(":");
            String[] afterTime = after.split(":");
            if (Integer.parseInt(beforeTime[0]) < Integer.parseInt(afterTime[0])) return true;
            if (Integer.parseInt(beforeTime[0]) == Integer.parseInt(afterTime[0])
                    && Integer.parseInt(beforeTime[1]) < Integer.parseInt(afterTime[1])) return true;
        } catch (Exception e) {
            return false;
        }
        return false;
    }

    public static Long getMillisecondsForDate(String date, Date appointmentDate) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(appointmentDate);
        calendar.set(Calendar.HOUR, Integer.parseInt(date.split(":")[0]));
        calendar.set(Calendar.MINUTE, Integer.parseInt(date.split(":")[1]));

        return calendar.getTimeInMillis();
    }

    public static Long getMillisecondsForDayDate(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        return calendar.getTimeInMillis();
    }

    public static List<AppointmentSlot> getAvailableSlots(DoctorSlot doctorSlot, Date appointmentDate, List<AppointmentResponse> alreadyBooked) {
        // 1 minute = 60 seconds 1 hour = 3600 seconds
        long slotTime = Long.parseLong(doctorSlot.getSlotDuration().toString()) * 60 * 1000;

        long start = getMillisecondsForDate(doctorSlot.getTimingStart(), appointmentDate);
        long end = getMillisecondsForDate(doctorSlot.getTimingEnd(), appointmentDate);

        long breakSt = getMillisecondsForDate(doctorSlot.getBreakStart(), appointmentDate);
        long breakEn = getMillisecondsForDate(doctorSlot.getBreakEnd(), appointmentDate);

        List<AppointmentSlot> slots = new ArrayList<>();
        long startDate;

        while (start + slotTime <= end) {

            startDate = start;
            start += slotTime;
            if ((start > breakSt && start <= breakEn)) {
                start = breakEn;
                continue;
            }
            if (start <= new Date().getTime()) continue;
            slots.add(AppointmentSlot.builder()
                    .doctorSlotId(doctorSlot.getId())
                    .appointmentStartTime(new Date(startDate))
                    .appointmentEndTime(new Date(start))
                    .booked(false)
                    .build());
        }
        DateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.");

        List<String> doctorAppointmentStartAndEndTime = alreadyBooked.stream().map(obj ->
                df.format(obj.getAppointmentStartTime()) + "" + df.format(obj.getAppointmentEndTime())
        ).collect(Collectors.toList());

        df.setTimeZone(TimeZone.getTimeZone("Asia/Kolkata"));
        if (doctorAppointmentStartAndEndTime != null && !doctorAppointmentStartAndEndTime.isEmpty()) {
            slots = slots.stream().map(obj -> {
                if (doctorAppointmentStartAndEndTime.contains(df.format(obj.getAppointmentStartTime()) + "" + df.format(obj.getAppointmentEndTime()))) {
                    obj.setBooked(true);
                }
                return obj;
            }).collect(Collectors.toList());
        }

        return slots;
    }

    public static String getQrCode(Patient patient, Integer width, Integer height) {
        StringBuilder sb = new StringBuilder();
        sb.append("Id :" + patient.getId() + System.lineSeparator());
        sb.append("Name :" + patient.getPersonalDetails().getFirstName() + " " + patient.getPersonalDetails().getLastName() + System.lineSeparator());
        sb.append("Mobile Number :" + patient.getPersonalDetails().getUser().getMobileNumber() + System.lineSeparator());
        sb.append("UHID :" + patient.getUhid() + System.lineSeparator());
        sb.append("Aadhar Card :" + patient.getPersonalDetails().getAadharNumber() + System.lineSeparator());

        return new QrCodeServiceImpl().generateQRCodeBase64(sb.toString(), width, height);
    }

    public static String getSuffix(int existing) {
        String newNumber = "";
        int uhNo;
        try {
            uhNo = existing;
        } catch (NumberFormatException e) {
            uhNo = Integer.valueOf(0);
        }
        int newUhid = uhNo + 1;
        if (newUhid < 999999) {
            newNumber = org.apache.commons.lang3.StringUtils.leftPad(String.valueOf(newUhid), 6, "0");
        } else {
            newNumber = String.valueOf(newUhid);
        }
        return newNumber;
    }

    public static String getPrefix(Organisation organisation) {
        String prefix = organisation.getPrefix().substring(0, 1);
        DateService dateService = new DateService();
        FinancialYear financialYear = dateService.getFinancialYear();
        Date startDate = financialYear.getStartDate();
        String dateformat = startDate.toString();
        String lastTwo = dateformat.substring(dateformat.length() - 2);
        return prefix.toUpperCase() + lastTwo + "-";
    }

    public static String formatAmount(Double amount) {
        return String.format("%.2f", amount);
    }
}
