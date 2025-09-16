package com.nexdew.sum.healthcare.model.response;


import com.nexdew.sum.healthcare.constants.PatientServiceType;
import com.nexdew.sum.healthcare.entity.OrderItem;
import com.nexdew.sum.healthcare.entity.UserProfile;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemDto {
    private String id;
    private String orderId;
    private double amount;
    private double finalAmount;
    private double discount;
    private int quantity;
    private String entityId;
    private String serviceId;
    private PatientServiceType serviceType;
    private String discountAuthorityId;
    private String discountAuthorityName;
    private String procedureName;
    private Double charges;
    private String departmentId;
    private String departmentName;

    public OrderItemDto(OrderItem oi){
        this.id = oi.getId();
        this.orderId = oi.getOrder().getId();
        this.amount = oi.getAmount();
        this.quantity = oi.getQuantity();
        this.finalAmount = oi.getFinalAmount();
        this.entityId = oi.getEntityId();
        this.discount = oi.getDiscount();
        this.serviceId = oi.getEntityId();
        this.procedureName = oi.getProcedureName();
        this.charges = oi.getCharges();
        this.serviceType = oi.getServiceType();
        if(oi.getDiscountAuthority() != null) {
            UserProfile discountAuthority = oi.getDiscountAuthority().getAuthority();

            this.discountAuthorityId = oi.getDiscountAuthority().getId();
            this.discountAuthorityName = discountAuthority.getFirstName() + " " + discountAuthority.getLastName();
        }

    }

}
