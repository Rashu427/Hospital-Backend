package com.nexdew.sum.healthcare.model.request;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class IpdBillRequest {


    private String receiptNo;

    private String uhidId;

    private String address;

    private  String patientName;


    private String category;

    private String receiptMode;

    private Date date;

    private String ipDetailId;

    private String age;

    private String gender;

    private String amount;
}
