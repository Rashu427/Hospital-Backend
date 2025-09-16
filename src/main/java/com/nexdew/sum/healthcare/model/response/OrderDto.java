package com.nexdew.sum.healthcare.model.response;
import com.nexdew.sum.healthcare.constants.OrderStatus;
import com.nexdew.sum.healthcare.constants.OrderType;
import com.nexdew.sum.healthcare.entity.Order;
import com.nexdew.sum.healthcare.model.dto.PatientServiceRecordDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDto {

    private PatientResponse patientDetails;
    private String id;
    private Date orderDate;
    private double totalAmount;
    private double paidAmount;
    private double discount;
    private double advance;
    private double netAmount;
    private OrderStatus orderStatus;
    private OrderType orderType;
    private Long receiptNo;
    private  String entityId;
    private List<OrderItemDto> orderItems;
    private List<TransactionDto> transactionDto;
    private List<PatientServiceRecordDTO> patientActiveServiceRecordDTOList;
    private String createdBy;
    private Date createdDate;
    private  Date dischargeDate;


    public  OrderDto(Order o){
        this.id = o.getId();
        this.orderDate = o.getOrderDate();
        this.totalAmount = o.getTotalAmount() != null ? o.getTotalAmount() : 0d;
        this.orderStatus = o.getOrderStatus();
        this.entityId = o.getEntityId();
        this.paidAmount = o.getNetAmount() != null ? o.getNetAmount() : 0d;
        this.orderType  = o.getOrderType();
        this.receiptNo  = o.getReceiptNo();
        this.createdBy = o.getCreatedBy();
        this.createdDate = o.getCreatedDate();
        this.discount=o.getDiscount();
    }

}
