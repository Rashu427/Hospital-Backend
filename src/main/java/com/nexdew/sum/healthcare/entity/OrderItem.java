package com.nexdew.sum.healthcare.entity;

import com.nexdew.sum.healthcare.constants.PatientServiceType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;

@Entity
@Data
@Builder
@Table(name = "order_item", schema = "organisation")
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem extends Auditable {

    @Id
    @Column(name = "order_item_id")
    private String id;
    @ManyToOne
    @JoinColumn(name = "order_id")
    private Order order;
    @ManyToOne
    @JoinColumn(name="discount_authority_type")
    private DiscountAuthority discountAuthority;
    private double amount;
    private int quantity;
    private double finalAmount;
    private boolean status;
    private double discount;
    private double charges;
    @Column(name = "service_type")
    @Enumerated(EnumType.STRING)
    private PatientServiceType serviceType;
    private String procedureName;
    @Column(unique=true)
    private String entityId;

    @ManyToOne
    @JoinColumn(name="associated_doctor_id")
    private Doctor doctor;

    public OrderItem(PatientServiceRecord patientServiceRecord ) {

        this.discountAuthority = patientServiceRecord.getDiscountAuthority();
        this.discount = patientServiceRecord.getDiscount();
        this.amount = patientServiceRecord.getAmount();
        this.quantity = patientServiceRecord.getQty();
        this.finalAmount = patientServiceRecord.getNetAmount();
        this.status = true;
        this.discount = patientServiceRecord.getDiscount();
        this.doctor = patientServiceRecord.getDoctor();
        this.serviceType = patientServiceRecord.getPatientServiceType();
        this.finalAmount = patientServiceRecord.getNetAmount();
        this.entityId = patientServiceRecord.getId();
        this.procedureName = patientServiceRecord.getProcedureName();
        this.charges = patientServiceRecord.getCharges();
    }
}
