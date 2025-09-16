package com.nexdew.sum.healthcare.model.request;

import lombok.Data;

@Data
public class IpdDocVisitGetRequest extends  FilterRequest {

    private String hospitalId;
    private String ipdId;
}
