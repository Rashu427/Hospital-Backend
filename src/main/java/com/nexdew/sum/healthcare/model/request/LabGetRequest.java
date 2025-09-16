package com.nexdew.sum.healthcare.model.request;

import lombok.Data;

@Data
public class LabGetRequest extends FilterRequest {
    private String labCode;
    private String hospitalId;
}
