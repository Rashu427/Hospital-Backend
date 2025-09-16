package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.constants.OrderStatus;
import com.nexdew.sum.healthcare.entity.Order;
import com.nexdew.sum.healthcare.entity.OrderItem;
import com.nexdew.sum.healthcare.model.response.OrderItemDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrderItemRepository extends JpaRepository<OrderItem,String>     {

    @Query(value = "select new com.nexdew.sum.healthcare.model.response.OrderItemDto(oi) from OrderItem oi where oi.order.id in (:orderIds) order by oi.createdDate desc")
    List<OrderItemDto> findByOrderIdIn(@Param("orderIds") List<String> orderIds);
//    @Query("select new com.nexdew.sum.healthcare.model.dto.AmountCountDto(count(*),sum(o.finalAmount)) from OrderItem  o where  (COALESCE(:hospitalId) is null or o.order.hospital.id=:hospitalId) and  o.createdAt between :startDate and :endDate  and o.serviceType='LAB_TEST' ")
//    AmountCountDto getLabsForDashboard(@Param("hospitalId") String hospitalId,@Param("startDate") Date startDate,@Param("endDate") Date endDate);

    List<OrderItem> findByOrderId(String id);
    @Query(value = "select new com.nexdew.sum.healthcare.model.response.OrderItemDto(oi) from OrderItem oi where oi.order.id = :orderId and oi.status=true order by oi.createdDate desc")
    List<OrderItemDto> findDetailOrderId(String orderId);
    Optional<OrderItem> findByEntityIdAndStatus(String entityId,boolean status);
    List<OrderItem> findByEntityIdInAndStatus(List<String> entityIds,boolean status);

    @Modifying
    @Query(value = "Update OrderItem i set i.status = false where  i.order.id=:orderId")
    void updateOrderItem(@Param("orderId") String orderId);
}
