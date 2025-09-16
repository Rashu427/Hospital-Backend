package com.nexdew.sum.healthcare.entity;

import com.nexdew.sum.healthcare.constants.IpdServiceType;
import com.nexdew.sum.healthcare.model.dto.IpdServiceRecordDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "ipd_service", schema = "organisation")
public class IpdServiceRecord extends Auditable{

    @Id
    private String id;

    @Column(name = "entity_id")
    private String entityId;

    @Column(name = "start_date")
    private Date startDate;

    @Column(name = "end_date")
    private Date endDate;

    @ManyToOne
    @JoinColumn(name = "ipd_detail")
    private IpdDetail ipdDetail;

    @Column(name = "is_recurring")
    private Boolean isRecurring;

    private Integer frequency;

    private  double charges;

    private double amount;

    private double discount;

    private double netAmount;

    private Boolean defaultService;

    private Boolean status;

    @Column(name="ipd_service_type")
    @Enumerated(EnumType.STRING)
    private IpdServiceType ipdServiceType;

    @ManyToOne
    private ControlUnit department;

    @ManyToOne
    @JoinColumn(name="discount_authority_type")
    private DiscountAuthority discountAuthority;

    public IpdServiceRecord(String id){
        this.id = id;
    }

    public IpdServiceRecord(IpdServiceRecordDto ipdServiceDto){
        this.id = ipdServiceDto.getId();
        this.entityId = ipdServiceDto.getEntityId();
        this.ipdDetail = ipdServiceDto.getIpdDetail() != null ? new IpdDetail(ipdServiceDto.getIpdDetail()) : null;
    }

}
