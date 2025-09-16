package com.nexdew.sum.healthcare.model.request;

import com.nexdew.sum.healthcare.constants.LabItemFormat;
import com.nexdew.sum.healthcare.entity.LabItem;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LabItemRequestResponse {

    private String id;

    @NotBlank(message = "Lab code can not be blank.")
    @NotNull(message = "Lab code can not be null")
    private String labItemCode;

    @NotBlank(message = "Lab item name can not be blank.")
    @NotNull(message = "Lab item name can not be null")
    private String labItemName;

    @NotBlank(message = "Lab item group can not be blank.")
    @NotNull(message = "Lab item group can not be null")
    private String group;

    private String unit;

    private String defaultValue;

    private LabItemFormat labItemFormat;

    private String method;

    private String guidelines;

    private List<LabItemRangeRequestResponse> labItemRanges;

    @NotBlank(message = "Hospital id can not be blank.")
    @NotNull(message = "Hospital id can not be null")
    private String hospitalId;

    private Date lastModifiedDate;

    public LabItemRequestResponse(LabItem labItem) {
        this.id = labItem.getId();
        this.labItemName = labItem.getName();
        this.labItemCode = labItem.getCode();
        this.group = labItem.getGroup().getValue();
        this.unit = labItem.getUnit().getValue();
        this.defaultValue = labItem.getDefaultValue().getValue();
        this.labItemFormat = labItem.getFormat();
        this.method = labItem.getMethod().getValue();
        this.hospitalId = labItem.getHospital().getId();
        this.lastModifiedDate = labItem.getLastModifiedDate();
    }
}
