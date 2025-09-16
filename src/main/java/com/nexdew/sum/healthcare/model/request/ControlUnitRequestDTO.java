package com.nexdew.sum.healthcare.model.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ControlUnitRequestDTO {
    private String id;

    private String type;

    private String value;

    private String description;

    private boolean status;

    private Date createdAt;

    private Date updatedAt;

    private String hospitalId;
}
