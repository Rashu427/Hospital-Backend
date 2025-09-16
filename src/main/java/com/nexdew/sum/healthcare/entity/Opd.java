package com.nexdew.sum.healthcare.entity;

import com.nexdew.sum.healthcare.constants.SlotBookingEnum;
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
@Table(name="organisation_opd", schema="organisation")
public class Opd extends Auditable  {

   @Id
   @Column(name="opd_id")
   private String id;

   @ManyToOne
   private Doctor doctor;

   @ManyToOne
   @JoinColumn(name = "referred_by")
   private ReferredUser referredBy;

   @Column(name="registration_amount")
   private Double registrationAmount;
   
   @Column(name="receipt_mode")
   private String receiptMode;

   @OneToOne
   @JoinColumn(name = "opd_type")
   private ControlUnit opdType;
   
   @Column(name = "weight")
   private Double weight;

   @Column(name = "weight_unit")
   private String weightUnit;

   @Column(name="registration_date_time")
   private Date registrationDateAndTime;

   @ManyToOne
   @JoinColumn(name = "organisation_id")
   private Organisation organisation;

   @ManyToOne
   @JoinColumn(name = "branch_id")
   private Branch hospital;

   @ManyToOne
   @JoinColumn(name = "patient_id")
   private Patient patient;

   @Column(name="received_Amount")
   private Double receivedAmount;
   
   @Column(name="bank_cash")
   private String bankCash;
   
   @Column(name="payment_ref_no")
   private String paymentRefNo;
   
   @Column(name="status")
   private boolean status;

   private String sequenceNumber;

   @Column(name="expired_at")
   private Date expiredAt;

   @Column(name = "appointment_id")
   private String appointmentId;

   @Column(name = "opd_status")
   private SlotBookingEnum opdStatus;

   private String orderId;

   public  Opd(String id)
   {
      this.id=id;
   }
}
