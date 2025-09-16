package com.nexdew.sum.healthcare.entity;

import com.nexdew.sum.healthcare.constants.OrderStatus;
import com.nexdew.sum.healthcare.constants.OrderType;
import com.nexdew.sum.healthcare.model.request.OrderRequest;
import lombok.*;
import org.hibernate.annotations.GenerationTime;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Data
@Builder
@Table(name = "order_details", schema = "organisation")
@NoArgsConstructor
@AllArgsConstructor
public class Order extends Auditable implements Serializable {

    @Id
    @Column(name = "order_id")
    private String id;

    @ManyToOne
    @JoinColumn(name = "user_profile_id")
    private UserProfile userProfile;

    private Date orderDate;

    private Double totalAmount;

    private Double netAmount;

    @Column(name = "order_status")
    @Enumerated(EnumType.STRING)
    private OrderStatus orderStatus;
    private String entityId;

    private Boolean status;

    @ManyToOne
    @JoinColumn(name = "organisation_id")
    private Organisation organisation;

    @ManyToOne
    @JoinColumn(name = "branch_id")
    private Branch hospital;

    @Column(name = "order_type")
    @Enumerated(EnumType.STRING)
    private OrderType orderType;

    private Long receiptNo;

    private String remark;

    @ManyToOne
    private DiscountAuthority discountAuthority;

    private Double discount;

    private Double paidAmount;

    public Order(OrderRequest orderRequest) {
         this.id = orderRequest.getId();
         this.entityId = orderRequest.getEntityId();
         this.organisation = orderRequest.getOrganisationId()!=null ? new Organisation(orderRequest.getOrganisationId()) :null;
         this.orderType = orderRequest.getOrderType();
         this.orderStatus = orderRequest.getOrderStatus();
         this.totalAmount = orderRequest.getTotalAmount();
         this.netAmount = orderRequest.getNetAmount();
         this.hospital = orderRequest.getBranchId() !=null ?new Branch(orderRequest.getBranchId()):null;
         this.status =true;
         this.userProfile =orderRequest.getUserProfileId()!=null ? new UserProfile(orderRequest.getUserProfileId()):null;
         this.orderDate = orderRequest.getOrderDate();
         this.receiptNo=orderRequest.getReceiptNo();
    }

}
