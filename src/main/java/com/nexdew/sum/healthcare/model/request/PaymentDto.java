package com.nexdew.sum.healthcare.model.request;

import com.nexdew.sum.healthcare.entity.Transaction;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentDto

{
    private  String id;
    @NotNull
    @NotBlank
    private String paymentMethod;
    @NotNull
    private double amount;
    private String upiNumber;
    private String transactionId;
    private String cardNumber;
    private String cardHolderName;
    private String transactionType;
    private String userProfileId;
    private String orderId;


//    public  PaymentDto(Transaction transaction)
//    {
//        this.amount=transaction.getAmount();
//        this.upiNumber=transaction.getUpiNumber();
//        this.cardNumber=transaction.getCardNumber();
//        this.cardHolderName=transaction.getCardHolderName();
//        this.transactionType=transaction.getTransactionType();
//        this.transactionId=transaction.getTransactionId();
//        this.paymentMethod=transaction.getPaymentMethod();
//        this.orderId=transaction.getOrder().getId();
//        this.userProfileId=transaction.getOrder().getUserProfile().getId();
//        this.id=transaction.getId();
//    }



}
