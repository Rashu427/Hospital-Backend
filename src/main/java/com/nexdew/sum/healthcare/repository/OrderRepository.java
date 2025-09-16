package com.nexdew.sum.healthcare.repository;

import com.nexdew.sum.healthcare.constants.OrderStatus;
import com.nexdew.sum.healthcare.constants.OrderType;
import com.nexdew.sum.healthcare.entity.Order;
import com.nexdew.sum.healthcare.model.response.OrderDto;
import com.nexdew.sum.healthcare.model.response.OrderListResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends BaseRepository<Order,String> {

    boolean existsByEntityId(String entityId);

    @Query(value = "Select new com.nexdew.sum.healthcare.model.response.OrderListResponse(o, ipd) from Order o left join IpdDetail ipd on ipd.id=o.entityId where o.status=true and o.hospital.id=:hospitalId" )
    Page<OrderListResponse> getOrders(
            @Param("hospitalId") String hospitalId,
            PageRequest pagination
    );

    @Query(value = "select new com.nexdew.sum.healthcare.model.response.OrderDto(o) from Order o where o.entityId=:id and o.status=true order by o.orderDate desc")
    OrderDto findByEntity(@Param("id") String id);

    @Query(value = "select new com.nexdew.sum.healthcare.model.response.OrderDto(o) from Order o where o.id=:id and o.status=true")
    OrderDto findOrderDetails(@Param("id") String id);

    @Query(value = "select new com.nexdew.sum.healthcare.model.response.OrderDto(o) from Order o where o.entityId=:id and o.status=true order by o.orderDate desc")
    List<OrderDto> findAllOrderByEntityId(@Param("id") String id);

    @Modifying
    @Query(value = "Update Order o set o.orderStatus = :orderStatus, o.remark=:remark where  o.id=:orderId")
    void updateOrder(@Param("orderId") String orderId, @Param("orderStatus") OrderStatus orderStatus, @Param("remark") String remark);


    @Query(value = "select count(*) from Order da where da.hospital.id=:hospitalId  and da.createdDate BETWEEN cast(cast(:startDate as text) as timestamp)  AND cast(cast(:endDate as text) as timestamp)")
    long getOrderReceiptNo(@Param(value = "hospitalId") String hospitalId, @Param(value = "startDate") Date startDate,@Param(value = "endDate") Date endDate);
    Optional<Order> findByHospitalId(String hospitalId);

    Optional<Order> findByEntityIdAndOrderTypeAndStatus(String entityId, OrderType orderStatus, Boolean status);



}
