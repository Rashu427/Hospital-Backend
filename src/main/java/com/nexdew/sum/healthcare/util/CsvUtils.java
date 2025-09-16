package com.nexdew.sum.healthcare.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

import com.nexdew.sum.healthcare.constants.PatientServiceType;
import com.nexdew.sum.healthcare.entity.ControlUnit;
import com.nexdew.sum.healthcare.entity.Service;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.web.multipart.MultipartFile;
public class CsvUtils {
    public static String TYPE = "text/csv";
    static String[] HEADERs = { "Id", "Title", "Description", "Published" };

    public static boolean hasCSVFormat(MultipartFile file) {

        if (!TYPE.equals(file.getContentType())) {
            return false;
        }
        return true;
    }

    public static List<ControlUnit> csvToControlUnit(InputStream is) {
        try (BufferedReader fileReader = new BufferedReader(new InputStreamReader(is, "UTF-8"));
             CSVParser csvParser = new CSVParser(fileReader,
                     CSVFormat.DEFAULT.withFirstRecordAsHeader().withIgnoreHeaderCase().withTrim());) {
            List<ControlUnit> controlUnits = new ArrayList<ControlUnit>();
            Iterable<CSVRecord> csvRecords = csvParser.getRecords();
            for (CSVRecord csvRecord : csvRecords) {
                ControlUnit controlUnit = ControlUnit.builder()
                        .id(HealthCareUtils.createUniqueId(csvRecord.get("value")))
                        .type(csvRecord.get("type"))
                        .value(csvRecord.get("value"))
                        .description(csvRecord.get("description"))
                        .status(Boolean.valueOf(Boolean.TRUE))
                        .build();
                controlUnits.add(controlUnit);
            }
            return controlUnits;
        } catch (IOException e) {
            throw new RuntimeException("fail to parse CSV file: " + e.getMessage());
        }
    }


    public static List<Service> csvToServiceMaster(InputStream is) {
        try (BufferedReader fileReader = new BufferedReader(new InputStreamReader(is, "UTF-8"));
             CSVParser csvParser = new CSVParser(fileReader,
                     CSVFormat.DEFAULT.withFirstRecordAsHeader().withIgnoreHeaderCase().withTrim());) {
            List<Service> serviceList = new ArrayList<Service>();
//            String uuid= String.valueOf(UUID.randomUUID());

            Iterable<CSVRecord> csvRecords = csvParser.getRecords();
            for (CSVRecord csvRecord : csvRecords) {
                Service service = Service.builder()
                        .id(HealthCareUtils.createUniqueId(csvRecord.get("serviceName")))
                        .dailyService(false)
                        .defaultService(false)
                        .chargesEditable(Boolean.valueOf(Boolean.TRUE))
                        .departmentId(csvRecord.get("departmentId"))
                        .echsNumber("1")
                        .opdCharges(Double.valueOf(csvRecord.get("charges")))
                        .ipdCharges(Double.valueOf(csvRecord.get("charges")))
                        .serviceName(csvRecord.get("serviceName"))
                        .restrictedService(false)
                        .serviceCodeNumber("101")
                        .status(Boolean.valueOf(Boolean.TRUE))
                        .serviceType(PatientServiceType.valueOf(csvRecord.get("serviceType")))
                        .status(Boolean.valueOf(Boolean.TRUE))
                        .build();
               serviceList.add(service);
            }
            return serviceList;
        } catch (IOException e) {
            throw new RuntimeException("fail to parse CSV file: " + e.getMessage());
        }
    }
}
