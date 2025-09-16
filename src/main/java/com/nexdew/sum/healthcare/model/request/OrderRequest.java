package com.nexdew.sum.healthcare.model.request;

import com.nexdew.sum.healthcare.constants.OrderStatus;
import com.nexdew.sum.healthcare.constants.OrderType;
import com.nexdew.sum.healthcare.constants.ServiceStatus;
import com.nexdew.sum.healthcare.entity.OrderItem;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderRequest {

    private String id;
    private ServiceStatus serviceStatus;
    private String entityId;
    private String userProfileId;
    private Date orderDate;
    private  Double totalAmount;
    private  Double netAmount;
    private OrderStatus orderStatus;
    private Boolean status;
    private  String organisationId;
    private String  branchId;
    private OrderType orderType;
    List<OrderItem> orderItems;
    private  long receiptNo;


}
