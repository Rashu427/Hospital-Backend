package com.nexdew.sum.healthcare.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "hospital_expenses",schema = "organisation")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Expense extends Auditable implements Serializable {

    @Id
    private String id;

    @ManyToOne
    private ControlUnit type;

    private double amount;

    @ManyToOne
    @JoinColumn(name = "doctor_id")
    private UserProfile approvedBy;

    @Column(name = "receiver_from")
    private String receiverOutSideStaff;

    @ManyToOne
    @JoinColumn(name = "receiver_from_id")
    private UserProfile receiverFromStaff;

    @Column(name = "is_receiver_staff")
    private boolean isReceiverStaff;

    @ManyToOne
    @JoinColumn(name = "hospital_id")
    private Branch hospital;

    private boolean status;
}
