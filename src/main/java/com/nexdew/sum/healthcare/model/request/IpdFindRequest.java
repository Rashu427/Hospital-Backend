package com.nexdew.sum.healthcare.model.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;


@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class IpdFindRequest extends FilterRequest {

    private String hospitalId;
    private String uhid;
    private String patientName;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private String startDate;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private String endDate;

}
