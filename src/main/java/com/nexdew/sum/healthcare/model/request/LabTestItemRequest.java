package com.nexdew.sum.healthcare.model.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LabTestItemRequest {

    private String id;
    private String labTestId;
    private String labTestItemId;
    private Integer displayOrder;
    private boolean status;

}
