package com.nexdew.sum.healthcare.model.dto;

import com.nexdew.sum.healthcare.entity.IpdServiceRecord;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class IpdServiceRecordDto {

    private String id;

    private String entityId;

    private String ipdDetail;

    private Date startDate;

    private Date endDate;

    private Boolean isRecurring;

    private Integer frequency;

    public  IpdServiceRecordDto(IpdServiceRecord ipdServiceRecord)
    {
        this.id=ipdServiceRecord.getId();
        this.entityId=ipdServiceRecord.getEntityId();
        this.ipdDetail=ipdServiceRecord.getIpdDetail().getId();
        /*
        this.startDate=ipdServiceRecord.getStartDate();
        this.endDate=ipdServiceRecord.getEndDate();
        this.frequency=ipdServiceRecord.getFrequency();
        this.isRecurring=ipdServiceRecord.getIsRecurring();

         */
    }
}
