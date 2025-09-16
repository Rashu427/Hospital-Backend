package com.nexdew.sum.healthcare.entity;

import com.nexdew.sum.healthcare.constants.IpdMode;
import com.nexdew.sum.healthcare.constants.IpdStatus;
import com.nexdew.sum.healthcare.constants.PaymentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Builder
@Table(name="ipd_detail", schema="organisation")
public class IpdDetail extends Auditable {

    @Id
    @Column(name="id")
    private String id;


    private String bedDetails;

    private String careOf;

    private boolean isMlc;

    @Column(name = "payment_type")
    @Enumerated(EnumType.STRING)
    private PaymentType paymentType;
    
    private boolean status;

    private boolean insurance;

    @ManyToOne
    private Doctor doctor;

    @ManyToOne
    @JoinColumn(name = "referred_by")
    private ReferredUser referredBy;

    @ManyToOne
    @JoinColumn(name = "branch_id")
    private Branch hospital;

    @ManyToOne
    @JoinColumn(name = "patient_id")
    private Patient patient;

    @OneToOne
    private IpdInsuranceDetail insuranceDetail;

    private String ipdNumber;

    @Enumerated(EnumType.STRING)
    private IpdMode mode;

    @Column(name = "ipd_status")
    @Enumerated(EnumType.STRING)
    private IpdStatus ipdStatus;

    @ManyToOne
    private ControlUnit department;

    private Date regDateTime;

    private Double advanceAmount;

    public IpdDetail(String id){
        this.id = id;
    }
}
