package com.nexdew.sum.healthcare.model.request;

import lombok.Data;

@Data
public class TpagetRequest extends  FilterRequest {

    private String hospitalId;
    private String name;
}
