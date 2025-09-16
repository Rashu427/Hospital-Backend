package com.nexdew.sum.healthcare.entity;

import com.nexdew.sum.healthcare.model.request.PaymentDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Data
@Builder
@Table(name = "transaction_details", schema = "organisation")
@NoArgsConstructor
@AllArgsConstructor
public class Transaction extends Auditable implements Serializable {

    @Id
    @Column(name = "id")
    private String id;
    @ManyToOne
    @JoinColumn(name = "order_id")
    private Order order;
    private String paymentMethod;
    private double amount;
    private String upiNumber;
    private String transactionId;
    private String cardNumber;
    private String cardHolderName;
    private String transactionType;

    @ManyToOne
    @JoinColumn(name = "user_profile_id")
    private UserProfile userProfile;

    public  Transaction(PaymentDto paymentDto)
    {
        this.paymentMethod=paymentDto.getPaymentMethod();
        this.amount=paymentDto.getAmount();
        this.transactionId= paymentDto.getTransactionId();
        this.cardNumber=paymentDto.getCardNumber();
        this.cardHolderName=paymentDto.getCardHolderName();
        this.transactionType=paymentDto.getTransactionType();
        this.upiNumber=paymentDto.getUpiNumber();
        this.order.setId(paymentDto.getOrderId());
        this.userProfile.setId(paymentDto.getUserProfileId());
        this.id=paymentDto.getId();

    }

}
