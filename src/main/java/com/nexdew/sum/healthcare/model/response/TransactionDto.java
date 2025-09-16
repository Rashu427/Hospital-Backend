package com.nexdew.sum.healthcare.model.response;

import com.nexdew.sum.healthcare.entity.Transaction;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionDto {

    private String id;

    private String  orderId;

    private String paymentMethod;

    private double amount;

    private String upiNumber;

    private String transactionId;

    private String cardNumber;

    private String cardHolderName;

    private String transactionType;

    public TransactionDto(Transaction t){
        this.id=t.getId();
        this.orderId=t.getOrder()!=null? t.getOrder().getId():null;
        this.paymentMethod=t.getPaymentMethod();
        this.amount=t.getAmount();
        this.upiNumber=t.getUpiNumber();
        this.transactionId=t.getTransactionId();
        this.cardNumber=t.getCardNumber();
        this.cardHolderName=t.getCardHolderName();
        this.transactionType=t.getTransactionType();
    }
}
