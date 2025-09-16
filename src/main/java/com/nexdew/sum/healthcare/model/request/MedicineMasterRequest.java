package com.nexdew.sum.healthcare.model.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MedicineMasterRequest {

    private UUID id;
    @NotNull(message = "Medicine cannot be null")
    private String medicineName;
    private String composition;
    private String hospitalId;

}
