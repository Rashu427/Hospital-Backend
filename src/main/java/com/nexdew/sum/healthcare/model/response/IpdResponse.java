package com.nexdew.sum.healthcare.model.response;


import com.nexdew.sum.healthcare.constants.IpdStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class IpdResponse {

    private String ipdId;
    private String ipdNo;
    private String wardId;
    private String wardName;
    private String bedNumber;
    private String roomNumber;
    private String roomId;
    private String bedId;
    private String patientId;
    private String patientName;
    private String doctorId;
    private String totalAmount;
    private String paidAmount;
    private Date   createdDate;
    private String uhidNo;
    private Date regDate;
    private IpdStatus ipdStatus;
}
