package com.nexdew.sum.healthcare.model.response;

import com.nexdew.sum.healthcare.constants.OrderStatus;
import com.nexdew.sum.healthcare.constants.OrderType;
import com.nexdew.sum.healthcare.entity.IpdDetail;
import com.nexdew.sum.healthcare.entity.Order;
import com.nexdew.sum.healthcare.entity.UserProfile;
import lombok.*;
import org.springframework.util.ObjectUtils;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderListResponse {

    private String id;
    private UserProfile patient;
    private Double totalAmount;
    private Double netAmount;
    private OrderStatus orderStatus;
    private String entityId;
    private OrderType orderType;
    private Long receiptNo;
    private Date lastModifiedDate;
    private String ipdNumber;

    public OrderListResponse(Order order, IpdDetail ipd) {
        if(!ObjectUtils.isEmpty(ipd)) {
            this.ipdNumber = ipd.getIpdNumber();
        }
        this.id = order.getId();
        this.patient = order.getUserProfile();
        this.totalAmount = order.getTotalAmount();
        this.netAmount = order.getNetAmount();
        this.orderStatus = order.getOrderStatus();
        this.entityId = order.getEntityId();
        this.orderType = order.getOrderType();
        this.receiptNo = order.getReceiptNo();
        this.lastModifiedDate = order.getLastModifiedDate();
    }
}
